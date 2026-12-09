package xiao.battleroyale.compat.neoforge.compat.iris;

// TODO: 26.4 的 Iris NeoForge 构建尚未发布，compileOnly 依赖仍是 mc26.3 构建，
//  其 IrisPipelines.assignPipeline 参数类型仍是已移除的 com.mojang.renderpearl.api.pipeline.RenderPipeline。
//  待 26.4 Iris 发布后恢复下面的调用与导入。
// import com.mojang.blaze3d.pipeline.RenderPipeline;
// import net.irisshaders.iris.pipeline.IrisPipelines;
// import net.irisshaders.iris.pipeline.programs.ShaderKey;

public class NeoIrisPipelines {

    private static class NeoIrisPipelinesHolder {
        private static final NeoIrisPipelines INSTANCE = new NeoIrisPipelines();
    }

    public static NeoIrisPipelines get() {
        return NeoIrisPipelinesHolder.INSTANCE;
    }

    private NeoIrisPipelines() {}

    public void registerSolid(Object renderPipeline) {
        // TODO: Iris 26.4 build unavailable, see file header.
        // RenderPipeline pipeline = (RenderPipeline) renderPipeline;
        // IrisPipelines.assignPipeline(pipeline, ShaderKey.BASIC_COLOR);
    }

    public void registerTranslucent(Object renderPipeline) {
        // TODO: Iris 26.4 build unavailable, see file header.
        // RenderPipeline pipeline = (RenderPipeline) renderPipeline;
        // IrisPipelines.assignPipeline(pipeline, ShaderKey.BASIC_COLOR);
    }
}
