package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

/** Zeigt bei umbenannten Items den echten Namen im Tooltip. */
public class RealName extends Feature {
    public RealName() { super("realname", "Echter Item-Name", "Zeigt bei umbenannten Items, was es wirklich ist.", Category.TOOLS, true); }

    @Override public boolean listed() { return false; }

    @Override
    public void init() {
        ItemTooltipCallback.EVENT.register((stack, ctx, type, lines) -> {
            if (!isOn() || !stack.has(DataComponents.CUSTOM_NAME) || lines.isEmpty()) return;
            lines.add(1, Component.literal("Eigentlich: ").append(stack.getItem().getName(stack)).withStyle(ChatFormatting.GRAY));
        });
    }
}
