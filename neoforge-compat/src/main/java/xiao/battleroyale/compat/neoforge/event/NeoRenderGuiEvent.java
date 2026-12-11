package xiao.battleroyale.compat.neoforge.event;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;
import xiao.battleroyale.api.event.EventType;
import xiao.battleroyale.api.event.IRenderGuiEvent;

public class NeoRenderGuiEvent extends NeoEvent implements IRenderGuiEvent {

    private final RenderHudEvent.Post event;

    public NeoRenderGuiEvent(Event event) {
        super(event);
        if (event instanceof RenderHudEvent.Post eventIn) {
            this.event = eventIn;
        } else {
            throw new RuntimeException("Expected RenderHudEvent.Post but received: " + event.getClass().getName());
        }
    }
    @Override public EventType getType() {
        return EventType.RENDER_GUI_EVENT;
    }

    @Override
    public GuiGraphicsExtractor getGuiGraphics() {
        return this.event.getGuiGraphics();
    }

    @Override
    public @Nullable CommandSourceStack createCommandSourceStack(@Nullable CommandSource source) {
        return null;
    }

    @Override public String getTextName() {
        return "NeoRenderGuiEvent";
    }
    @Override public Component getDisplayName() {
        return Component.literal(getTextName());
    }
}