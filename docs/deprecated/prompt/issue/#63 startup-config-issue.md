> #63 提示词

# 

```
目前排查出来DefaultZone里generateZoneNotification14在26.3/26.4生成的配置文件里，MessageFuncEntry的title等三个字段都是空字符串，排查下原因，找一下最早是哪个版本开始引入的问题，老版本的环境可从CGC各个worktree借（CGC跟CBR支持的版本数一样）
```

# 

```
目前怀疑是BattleRoyale#STATIC_REGISTRIES的问题，看下对不对
```

# 

STATIC_REGISTRIES 的假设需要运行时证据确认。我启动一次 26.4 开发服务器，让它在空配置目录下自动生成 example.json，观察日志和文件。

服务端这次启动完成了。查看日志和生成的 example.json。

开发服务器的启动被 dev 环境自身的类加载问题挡住了。我改用更直接的方式：用 core 的 runtime classpath 跑一个最小程序，实测 registries 为 null（CommonSetup 时的状态）与已设置两种情况下的序列化结果。

运行时复现成功：registries 为 null 时三个字段都写成空字符串。看一下生成文件确认。

复现完成。清理我为复现创建的临时运行目录和日志。

排查结论：你的怀疑是对的，根因确实在 `BattleRoyale#STATIC_REGISTRIES` 的初始化时序，而且它比 26.3 更早就存在。

## 触发链路

1. [DefaultZone.java:343](core/src/main/java/xiao/battleroyale/config/common/game/zone/defaultconfigs/DefaultZone.java:343) 构造 `MessageFuncEntry`（title/subtitle/actionBar 都是 `Component`）。
2. `toJson()` 通过 [MessageFuncEntry.java:72](core/src/main/java/xiao/battleroyale/config/common/game/zone/zonefunc/MessageFuncEntry.java:72) 调 `StringUtils.componentToString`。
3. [StringUtils.java:128](core/src/main/java/xiao/battleroyale/util/StringUtils.java:128) 里：

```java
HolderLookup.Provider registries = BattleRoyale.getStaticRegistries();
if (component == null || registries == null) {
    return "";
}
```

4. `STATIC_REGISTRIES` 只在 [ModEvent.java:23](core/src/main/java/xiao/battleroyale/init/ModEvent.java:23) 的 `onServerStarting` 赋值。
5. 但默认配置在更早的 [CommonSetup.java:23](core/src/main/java/xiao/battleroyale/init/CommonSetup.java:23)（`FMLCommonSetupEvent`）就通过 `reloadAllConfigs()` → `initializeDefaultConfigsIfEmpty()` 生成了。此时 registries 为 null，三个组件字段全部序列化成 `""`。

我用 26.4 的 core runtime classpath 直接调用 `DefaultZone.generateDefaultConfigs` 实测复现：registries 为 null 时日志打印 `HolderLookup.Provider is being accessed too early or has not been set!`，生成的 example.json 中 zone 14 的 `title`/`subtitle`/`actionBar` 均为 `""`，与报告完全一致。

## 为什么启动时补的 reload 没修好

`cb07e5d5 "Additional configs reloading to fix HolderLookup.Provider requirement"` 在 `onServerStarting` 补了一次 `reloadAllConfigs`，但那次只是重新**读取**已经写坏的文件：`parseComponentString("")` 解析失败返回 null，再回落到 `Component.empty()`，不会重新生成或回写文件。所以磁盘文件和内存里的值都一直是空的。

## 最早引入版本

引入点是 `82da0ace "Port to Forge 1.21.1"`（2025-10-04）：该 commit 把 `componentToString` 从无参的 `Component.Serializer.toJson(component)` 改成依赖 registries 的版本，并在 null 时返回 `""`。

- 1.20.4 及更早：不依赖 registries，CommonSetup 阶段生成是正确的。
- **1.21.1 起**（1.21.1 forge/neoforge、1.21.4、1.21.6、1.21.10、1.21.11、26.1.x/26.1.2、26.2、26.3、26.4）：相关代码逐字一致（我对比了 `StringUtils`、`BattleRoyale`、`ModEvent`、`CommonSetup`、`_SubReloadConfigs`、`MessageFuncEntry`、`DefaultZone`），因此 26.3/26.4 并不是引入点，只是干净配置目录下首次生成时暴露出来。旧分支若删掉配置目录再启动，按代码应同样复现——但我没有在旧分支实机上跑过，只做了源码对比。

## 修复方向（未改动代码）

- 把默认配置的生成从 `CommonSetup` 延后到 `ServerStarting` 之后（最直接，但要确认客户端配置的早期加载需求）；
- 或让 `componentToString` 在 registries 为 null 时退化为不带 `RegistryOps` 的 `JsonOps` 编码（对示例里的字面文本组件足够）；
- 或更早设置 `STATIC_REGISTRIES`（例如从静态注册表构造 provider，需确认 CommonSetup 时 Bootstrap 是否已完成）。
- 另外建议 registries 为 null 时不要再静默返回 `""`，至少对生成场景 fail loud，否则同类问题还会被静默吞掉。
