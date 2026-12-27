package mx.vv;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** El bichito: se mete en bloques de cualquier version y los convierte en bloques vivos. */
public class BichitoEntity extends PathfinderMob {
	private static final Set<Block> BANNED = Set.of(Blocks.BEDROCK, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.ANCIENT_DEBRIS,
			Blocks.NETHERITE_BLOCK, Blocks.REINFORCED_DEEPSLATE);

	public BichitoEntity(EntityType<? extends BichitoEntity> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new RandomStrollGoal(this, 1.0));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel sl && this.tickCount % 10 == 0 && this.random.nextFloat() < 0.08f) {
			Direction d = Direction.getRandom(this.random);
			BlockPos p = this.blockPosition().relative(d);
			tryMerge(sl, p);
		}
	}

	private boolean allowed(ServerLevel sl, BlockPos p, BlockState s) {
		if (s.isAir() || !s.getFluidState().isEmpty()) return false;
		if (BANNED.contains(s.getBlock())) return false;
		if (s.getDestroySpeed(sl, p) < 0) return false;
		BlockEntity be = sl.getBlockEntity(p);
		return be == null || be instanceof Container;
	}

	private void tryMerge(ServerLevel sl, BlockPos p) {
		BlockState s = sl.getBlockState(p);
		if (!allowed(sl, p, s)) return;
		List<ItemStack> contents = new ArrayList<>();
		BlockEntity be = sl.getBlockEntity(p);
		if (be instanceof Container c) {
			for (int i = 0; i < c.getContainerSize(); i++) {
				ItemStack it = c.getItem(i);
				if (!it.isEmpty()) contents.add(it.copy());
				c.setItem(i, ItemStack.EMPTY);
			}
		}
		// bloques de dos mitades: se quita la otra mitad sin drops
		if (s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			boolean lower = s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
			BlockPos other = lower ? p.above() : p.below();
			sl.setBlock(other, Blocks.AIR.defaultBlockState(), 50);
			if (!lower) { s = sl.getBlockState(p.below()); p = p.below(); }
			sl.setBlock(p, Blocks.AIR.defaultBlockState(), 50);
		} else if (s.getBlock() instanceof BedBlock) {
			Direction f = s.getValue(BedBlock.FACING);
			boolean foot = s.getValue(BedBlock.PART) == BedPart.FOOT;
			BlockPos other = foot ? p.relative(f) : p.relative(f.getOpposite());
			sl.setBlock(other, Blocks.AIR.defaultBlockState(), 50);
			sl.setBlock(p, Blocks.AIR.defaultBlockState(), 50);
		} else {
			sl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
		}
		LivingBlockEntity lb = VV.LIVING_BLOCK.create(sl, EntitySpawnReason.MOB_SUMMONED);
		if (lb != null) {
			lb.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, this.random.nextFloat() * 360f, 0f);
			lb.setBlock(s, contents);
			sl.addFreshEntity(lb);
			this.discard();
		}
	}
}
