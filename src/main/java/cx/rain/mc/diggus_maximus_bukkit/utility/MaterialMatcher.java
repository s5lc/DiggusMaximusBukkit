package cx.rain.mc.diggus_maximus_bukkit.utility;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class MaterialMatcher {
    private final Set<Material> materials = new HashSet<>();

    private final List<Tag<Material>> tags = new ArrayList<>();

    private MaterialMatcher(Collection<String> specs, String tagRegistry, Predicate<Material> filter,
                            Consumer<String> onUnknown) {
        for (var spec : specs) {
            var trimmed = spec.trim();
            if (trimmed.startsWith("#")) {
                var key = NamespacedKey.fromString(trimmed.substring(1));
                var tag = key != null ? Bukkit.getTag(tagRegistry, key, Material.class) : null;
                if (tag != null) {
                    tags.add(tag);
                } else {
                    onUnknown.accept(spec);
                }
            } else {
                var material = Material.matchMaterial(trimmed);
                if (material != null && filter.test(material)) {
                    materials.add(material);
                } else {
                    onUnknown.accept(spec);
                }
            }
        }
    }

    public static MaterialMatcher ofBlocks(Collection<String> specs, Consumer<String> onUnknown) {
        return new MaterialMatcher(specs, Tag.REGISTRY_BLOCKS, Material::isBlock, onUnknown);
    }

    public static MaterialMatcher ofItem(String spec, Consumer<String> onUnknown) {
        return new MaterialMatcher(List.of(spec), Tag.REGISTRY_ITEMS, Material::isItem, onUnknown);
    }

    public boolean matches(Material material) {
        if (materials.contains(material)) {
            return true;
        }

        for (var tag : tags) {
            if (tag.isTagged(material)) {
                return true;
            }
        }
        return false;
    }
}
