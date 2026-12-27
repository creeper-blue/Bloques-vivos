package mx.vv;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;

public class VVClient implements ClientModInitializer {
	private static <T extends net.minecraft.world.entity.Entity> void reg(EntityType<T> t, EntityRendererProvider<T> p) {
		ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(t));
		Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, p);
	}

	@Override
	public void onInitializeClient() {
		reg(VV.BICHITO, BichitoRenderer::new);
		reg(VV.LIVING_BLOCK, InvisibleRenderer::new);
	}
}
