package net.awyvrix.genetics.content.commands.impl;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.awyvrix.genetics.content.commands.CommandUtils;
import net.awyvrix.genetics.content.data.ModDataComponents;
import net.awyvrix.genetics.content.data.custom.Allele;
import net.awyvrix.genetics.content.data.custom.AllelePair;
import net.awyvrix.genetics.content.data.custom.GeneType;
import net.awyvrix.genetics.content.data.custom.GeneValue;
import net.awyvrix.genetics.content.data.samples.BloodSample;
import net.awyvrix.genetics.content.inits.ModItems;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class AddBloodCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> register() {
        return literal("add")
                .then(argument("gene", StringArgumentType.word())
                        .suggests((context, builder) ->
                                SharedSuggestionProvider.suggest(Arrays.stream(
                                        GeneType.values()).map(GeneType::getLowerCaseName), builder
                                )
                        )
                        .then(argument("purity", IntegerArgumentType.integer(-100, 100))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayer();
                                    GeneType gene = CommandUtils.getEnum(ctx, "gene", GeneType.class);
                                    int purity = IntegerArgumentType.getInteger(ctx, "purity");

                                    if (player == null) return 1;
                                    ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
                                    AllelePair pair =  new AllelePair(new Allele("a", false), new Allele("a", false));

                                    if (!stack.has(ModDataComponents.BLOOD_SAMPLE)) return 0;
                                    List<GeneValue> lst = new ArrayList<>(stack.get(ModDataComponents.BLOOD_SAMPLE).genes());
                                    lst.add(new GeneValue(gene, purity, pair));

                                    if (stack.is(ModItems.SYRINGE.get())) {
                                        stack.set(ModDataComponents.BLOOD_SAMPLE, new BloodSample(lst, 100, 5));
                                    }
                                    CommandUtils.success(ctx, Component.literal("Gene successfully modified"));
                                    return 1;
                                    }
                                )
                        )
                );
    }
}