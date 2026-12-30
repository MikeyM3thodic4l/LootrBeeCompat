package com.example.lootrbeecompat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class CompatChecks {
    private CompatChecks() {}

    public static boolean isSussyBee(Object bee) {
        Object tag = invoke(bee, "getNBTData");
        Object value = invoke(tag, "getString", new Class<?>[]{String.class}, "postPollination");
        return "sus".equals(value);
    }

    public static boolean isOpenedLootrBrushable(Level level, BlockPos pos) {
        if (level == null || pos == null || !level.isLoaded(pos)) return false;
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || !be.getClass().getName().endsWith("LootrBrushableBlockEntity")) return false;
        Object opened = invoke(be, "hasBeenOpened");
        return Boolean.TRUE.equals(opened);
    }

    public static boolean replaceOpenedLootrWithVanilla(Object bee) {
        Object posObject = readField(bee, "savedFlowerPos");
        if (!(posObject instanceof BlockPos pos)) return false;
        Object levelObject = invoke(bee, "level");
        if (!(levelObject instanceof Level level) || !isOpenedLootrBrushable(level, pos)) return false;

        BlockState oldState = level.getBlockState(pos);
        String path = oldState.getBlock().builtInRegistryHolder().key().location().getPath();
        if (path.contains("sand")) {
            level.setBlock(pos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
            return true;
        }
        if (path.contains("gravel")) {
            level.setBlock(pos, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), 3);
            return true;
        }
        return false;
    }

    public static Object outerBee(Object pollinateGoal) {
        return readField(pollinateGoal, "this$0");
    }

    public static Object invoke(Object target, String name) {
        return invoke(target, name, new Class<?>[0]);
    }

    public static Object invoke(Object target, String name, Class<?>[] parameterTypes, Object... args) {
        if (target == null) return null;
        try {
            Method method = target.getClass().getMethod(name, parameterTypes);
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static Object readField(Object target, String name) {
        if (target == null) return null;
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        return null;
    }
}
