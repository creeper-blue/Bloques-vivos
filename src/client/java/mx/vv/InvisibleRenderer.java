package mx.vv;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/** No dibuja nada: el bloque lo dibuja la entidad block_display que lo acompana. */
public class InvisibleRenderer<T extends Entity> extends EntityRenderer<T, EntityRenderState> {
	public InvisibleRenderer(EntityRendererProvider.Context ctx) { super(ctx); }

	@Override
	public EntityRenderState createRenderState() { return new EntityRenderState(); }
}
