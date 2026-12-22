package com.mrcrayfish.furniture.tileentity;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import com.mrcrayfish.furniture.event.FreezerFuelTimeCallback;
import com.mrcrayfish.furniture.item.crafting.FreezerSolidifyRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.google.common.collect.Maps;
import com.mrcrayfish.furniture.block.FreezerBlock;
import com.mrcrayfish.furniture.core.ModBlockEntities;
import com.mrcrayfish.furniture.core.ModRecipeTypes;
import com.mrcrayfish.furniture.core.ModSounds;
import com.mrcrayfish.furniture.inventory.container.FreezerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;
import java.util.Map;

/**
 * Author: MrCrayfish
 */
public class FreezerBlockEntity extends BasicLootBlockEntity implements ExtendedMenuProvider<BlockPos>
{
    private static final int[] SLOTS_SOURCE = new int[]{0};
    private static final int[] SLOTS_FUEL = new int[]{1};
    private static final int[] SLOTS_RESULT = new int[]{2};

    private int fuelTime;
    private int fuelTimeTotal;
    private int freezeTime;
    private int freezeTimeTotal;

    protected final SimpleContainerData freezerData = new SimpleContainerData(4)
    {
        @Override
        public int get(int index)
        {
            switch(index)
            {
                case 0:
                    return fuelTime;
                case 1:
                    return fuelTimeTotal;
                case 2:
                    return freezeTime;
                case 3:
                    return freezeTimeTotal;
                default:
                    return 0;
            }
        }

        @Override
        public void set(int index, int value)
        {
            switch(index)
            {
                case 0:
                    fuelTime = value;
                    break;
                case 1:
                    fuelTimeTotal = value;
                    break;
                case 2:
                    freezeTime = value;
                    break;
                case 3:
                    freezeTimeTotal = value;
                    break;
            }

        }
    };

    private final Map<ResourceKey<Recipe<?>>, Integer> usedRecipeCount = Maps.newHashMap();

    protected FreezerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state);
    }

    public FreezerBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.FREEZER, pos, state);
    }
    
    public static void serverTick(Level level, BlockPos pos, BlockState state, FreezerBlockEntity blockEntity)
    {
        boolean freezing = blockEntity.isFreezing();
        boolean shouldMarkDirty = false;

        if(blockEntity.isFreezing())
        {
            --blockEntity.fuelTime;
        }

        ItemStack fuelStack = blockEntity.items.get(1);
        if(blockEntity.isFreezing() || !fuelStack.isEmpty() && !blockEntity.items.get(0).isEmpty())
        {
            RecipeHolder<FreezerSolidifyRecipe> recipe = blockEntity.findRecipe();
            if(!blockEntity.isFreezing() && blockEntity.canFreeze(recipe))
            {
                blockEntity.fuelTime = blockEntity.getFreezeTime(fuelStack);
                blockEntity.fuelTimeTotal = blockEntity.fuelTime;
                if(blockEntity.isFreezing())
                {
                    shouldMarkDirty = true;
                    blockEntity.items.set(1, consumeOne(fuelStack));
                }
            }

            if(blockEntity.isFreezing() && blockEntity.canFreeze(recipe))
            {
                ++blockEntity.freezeTime;
                if(blockEntity.freezeTime == blockEntity.freezeTimeTotal)
                {
                    blockEntity.freezeTime = 0;
                    blockEntity.freezeTimeTotal = blockEntity.getFreezeTime();
                    blockEntity.freeze(recipe);
                    shouldMarkDirty = true;
                }
            }
            else
            {
                blockEntity.freezeTime = 0;
            }
        }
        else if(blockEntity.freezeTime > 0)
        {
            blockEntity.freezeTime = Mth.clamp(blockEntity.freezeTime - 2, 0, blockEntity.freezeTimeTotal);
        }

        if(shouldMarkDirty)
        {
            blockEntity.setChanged();
        }
    }

    private boolean isFreezing()
    {
        return this.fuelTime > 0;
    }

    public int getFreezeTime(ItemStack stack)
    {
        if(stack.isEmpty())
        {
            return 0;
        }
        else if(stack.getItem() == Items.ICE)
        {
            return 2000;
        }
        else if(stack.getItem() == Items.BLUE_ICE)
        {
            return 162000;
        }
        else if(stack.getItem() == Items.PACKED_ICE)
        {
            return 18000;
        }
        return FreezerFuelTimeCallback.EVENT.invoker().getFuelTime(stack);
    }

    private boolean canFreeze(@Nullable RecipeHolder<FreezerSolidifyRecipe> recipe)
    {
        if(!this.items.get(0).isEmpty() && recipe != null)
        {
            ItemStack outputStack = recipe.value().assemble(new SingleRecipeInput(this.items.get(0)));
            if(outputStack.isEmpty())
            {
                return false;
            }

            ItemStack resultStack = this.items.get(2);
            if(resultStack.isEmpty())
            {
                return true;
            }
            else if(!ItemStack.isSameItem(resultStack, outputStack))
            {
                return false;
            }
            else if(resultStack.getCount() + outputStack.getCount() <= this.getMaxStackSize() && resultStack.getCount() + outputStack.getCount() <= resultStack.getMaxStackSize())
            {
                return true;
            }
            else
            {
                return resultStack.getCount() + outputStack.getCount() <= outputStack.getMaxStackSize();
            }
        }
        return false;
    }

    private void freeze(@Nullable RecipeHolder<FreezerSolidifyRecipe> recipe)
    {
        if(recipe != null && this.canFreeze(recipe))
        {
            ItemStack sourceStack = this.items.get(0);
            ItemStack outputStack = recipe.value().assemble(new SingleRecipeInput(this.items.get(0)));
            ItemStack resultStack = this.items.get(2);
            if(resultStack.isEmpty())
            {
                this.items.set(2, outputStack.copy());
            }
            else if(resultStack.getItem() == outputStack.getItem())
            {
                resultStack.grow(outputStack.getCount());
            }

            if(!this.level.isClientSide())
            {
                this.usedRecipeCount.merge(recipe.id(), 1, Integer::sum);
            }

            this.items.set(0, consumeOne(sourceStack));
        }
    }

    @Override
    public int getContainerSize()
    {
        return 3;
    }

    @Override
    public void setItem(int index, ItemStack stack)
    {
        super.setItem(index, stack);
        if(index == 0)
        {
            this.freezeTimeTotal = this.getFreezeTime();
            this.freezeTime = 0;
            this.setChanged();
        }
    }

    @Override
    protected Component getDefaultName()
    {
        return Component.translatable("container.cfm.freezer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory)
    {
        return new FreezerMenu(windowId, playerInventory, this);
    }

    @Override
    public boolean isMatchingContainerMenu(AbstractContainerMenu menu)
    {
        return menu instanceof FreezerMenu freezerMenu && freezerMenu.getBlockEntity() == this;
    }

    @Override
    public int[] getSlotsForFace(Direction direction)
    {
        switch(direction)
        {
            case UP:
                return SLOTS_SOURCE;
            case DOWN:
                return SLOTS_RESULT;
            default:
                return SLOTS_FUEL;
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction)
    {
        return this.canPlaceItem(index, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
    {
        return index == 2;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack)
    {
        if(index == 2)
        {
            return false;
        }
        else if(index != 1)
        {
            return true;
        }
        return this.getFreezeTime(stack) > 0;
    }

    public ContainerData getFreezerData()
    {
        return this.freezerData;
    }

    @Override
    public void onOpen(Level level, BlockPos pos, BlockState state)
    {
        this.playDoorSound(state, ModSounds.BLOCK_FRIDGE_OPEN);
        this.setDoorState(state, true);
    }

    @Override
    public void onClose(Level level, BlockPos pos, BlockState state)
    {
        this.playDoorSound(state, ModSounds.BLOCK_FRIDGE_CLOSE);
        this.setDoorState(state, false);
    }

    private void playDoorSound(BlockState state, SoundEvent event)
    {
        Vec3i directionVec = state.getValue(FreezerBlock.DIRECTION).getOpposite().getUnitVec3i();
        double x = this.worldPosition.getX() + 0.5D + directionVec.getX() / 2.0D;
        double y = this.worldPosition.getY() + 0.5D + directionVec.getY() / 2.0D;
        double z = this.worldPosition.getZ() + 0.5D + directionVec.getZ() / 2.0D;
        Level level = this.getLevel();
        if(level != null)
        {
            level.playSound(null, x, y, z, event, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private void setDoorState(BlockState state, boolean open)
    {
        Level level = this.getLevel();
        if(level != null)
        {
            level.setBlock(this.getBlockPos(), state.setValue(FreezerBlock.OPEN, open), 3);
        }
    }

    /** The stack without one item, or what that item leaves behind. */
    private static ItemStack consumeOne(ItemStack stack)
    {
        ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
        stack.shrink(1);
        return stack.isEmpty() && remainder != null ? remainder.create() : stack;
    }

    /** Recipes live on the server; the client never finds one. */
    @Nullable
    private RecipeHolder<FreezerSolidifyRecipe> findRecipe()
    {
        return this.level instanceof ServerLevel serverLevel ? findRecipe(serverLevel, this.items.get(0)) : null;
    }

    @Nullable
    public static RecipeHolder<FreezerSolidifyRecipe> findRecipe(ServerLevel level, ItemStack stack)
    {
        return level.recipeAccess().getRecipeFor(ModRecipeTypes.FREEZER_SOLIDIFY, new SingleRecipeInput(stack), level).orElse(null);
    }

    protected int getFreezeTime()
    {
        RecipeHolder<FreezerSolidifyRecipe> recipe = this.findRecipe();
        return recipe != null ? recipe.value().cookingTime() : 300;
    }

    public void spawnExperience(ServerPlayer player)
    {
        ServerLevel level = player.level();
        this.usedRecipeCount.forEach((id, count) -> level.recipeAccess().byKey(id).ifPresent(recipe -> {
            if(recipe.value() instanceof FreezerSolidifyRecipe solidify)
            {
                float experience = count * solidify.experience();
                int amount = Mth.floor(experience);
                if(level.getRandom().nextFloat() < Mth.frac(experience))
                {
                    amount++;
                }
                ExperienceOrb.award(level, player.position().add(0, 0.5, 0), amount);
            }
        }));
        this.usedRecipeCount.clear();
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player)
    {
        return this.worldPosition;
    }

    @Override
    protected void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        this.freezeTime = input.getIntOr("FreezeTime", 0);
        this.freezeTimeTotal = input.getIntOr("FreezeTimeTotal", 0);
        this.fuelTime = input.getIntOr("FuelTime", 0);
        this.fuelTimeTotal = this.getFreezeTime(this.items.get(1));
        this.usedRecipeCount.clear();
        int recipesUsedSize = input.getShortOr("RecipesUsedSize", (short) 0);
        for(int i = 0; i < recipesUsedSize; i++)
        {
            int amount = input.getIntOr("RecipeAmount" + i, 0);
            input.read("RecipeLocation" + i, Recipe.KEY_CODEC).ifPresent(id -> this.usedRecipeCount.put(id, amount));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.putInt("FreezeTime", this.freezeTime);
        output.putInt("FreezeTimeTotal", this.freezeTimeTotal);
        output.putInt("FuelTime", this.fuelTime);
        output.putShort("RecipesUsedSize", (short) this.usedRecipeCount.size());
        int i = 0;
        for(Map.Entry<ResourceKey<Recipe<?>>, Integer> entry : this.usedRecipeCount.entrySet())
        {
            output.store("RecipeLocation" + i, Recipe.KEY_CODEC, entry.getKey());
            output.putInt("RecipeAmount" + i, entry.getValue());
            i++;
        }
    }
}
