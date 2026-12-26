package de.emregk9.hud;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.emregk9.Gfx;
import de.emregk9.core.Chat;
import de.emregk9.core.RowsHud;
import de.emregk9.core.Store;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Merkt sich dein Inventar als Kampf-Kit und zeigt, was fehlt. Nur Anzeige. */
public class KitHud extends RowsHud {
    private final List<Row> missing = new ArrayList<>();

    public KitHud() {
        super("kit", "Kampf-Kit", "Inventar merken und sehen, was dir fehlt.", false, 0.80f, 0.55f);
        action("Aktuelles Inventar als Kit speichern", this::save);
        action("Kit löschen", () -> { Store.put(id, "items", null); Store.saveNow(); missing.clear(); });
    }

    private static Map<String, Integer> count(Minecraft mc) {
        Map<String, Integer> m = new LinkedHashMap<>();
        var inv = mc.player.getInventory();
        for (int k = 0; k < inv.getContainerSize(); k++) {
            ItemStack s = inv.getItem(k);
            if (!s.isEmpty()) m.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum);
        }
        return m;
    }

    private void save() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        JsonObject o = new JsonObject();
        count(mc).forEach(o::addProperty);
        Store.put(id, "items", o);
        Store.saveNow();
        Chat.info("Kit gespeichert (" + o.size() + " Item-Arten).");
    }

    @Override
    public void tick(Minecraft mc) {
        if (mc.player == null || mc.player.tickCount % 10 != 0) return;
        missing.clear();
        JsonElement e = Store.json(id, "items");
        if (e == null || !e.isJsonObject()) return;
        Map<String, Integer> have = count(mc);
        for (var x : e.getAsJsonObject().entrySet()) {
            int lack = x.getValue().getAsInt() - have.getOrDefault(x.getKey(), 0);
            Identifier iid = Identifier.tryParse(x.getKey());
            if (lack > 0 && iid != null && missing.size() < 10)
                missing.add(new Row(new ItemStack(BuiltInRegistries.ITEM.getValue(iid)).getHoverName().getString(), "-" + lack, Gfx.BAD));
        }
    }

    @Override protected String title() { return "Fehlt im Kit"; }

    @Override
    protected void rows(Minecraft mc, List<Row> out, boolean preview) {
        out.addAll(missing);
        if (out.isEmpty() && preview) out.add(new Row("Goldener Apfel", "-12", Gfx.BAD));
    }
}
