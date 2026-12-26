package cx.rain.mc.diggus_maximus_bukkit.utility;

import net.minecraft.resources.Identifier;
import org.bukkit.NamespacedKey;

public class IdentifierHelper {
    public static Identifier toIdentifier(NamespacedKey key) {
        return Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey());
    }

    public static NamespacedKey toNamespacedKey(Identifier id) {
        return new NamespacedKey(id.getNamespace(), id.getPath());
    }
}
