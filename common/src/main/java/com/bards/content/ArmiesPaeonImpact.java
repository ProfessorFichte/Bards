package com.bards.content;

import com.bards.BardsMod;
import com.bards.effect.BardsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import com.mrpg_lib.util.CustomMethods;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.event.SpellHandlers;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.SpellModifiers;
import net.spell_power.api.SpellPower;

import java.util.LinkedHashSet;

public class ArmiesPaeonImpact implements SpellHandlers.CustomImpact {
    private static final Identifier ARMYS_PAEON = Identifier.of(BardsMod.MOD_ID, "armys_paeon");

    @Override
    public SpellHandlers.ImpactResult onSpellImpact(
            RegistryEntry<Spell> spell,
            SpellPower.Result powerResult,
            LivingEntity caster,
            Entity target,
            SpellExecution.ImpactContext context
    ) {
        var paeon = caster.getStatusEffect(BardsEffects.ARMYS_PAEON.entry);
        if (paeon == null) {
            return new SpellHandlers.ImpactResult(false, false);
        }
        double highestDamageAttribute = CustomMethods.getHighestDamageAttribute(caster);
        int effectAmplifier = paeon.getAmplifier() + 1;
        float damageMultiplier = BardsMod.tweaksConfig.value.armies_paeon_impact_multiplier * effectAmplifier;

        target.timeUntilRegen = 0;
        target.damage(target.getDamageSources().magic(), (float) (highestDamageAttribute * damageMultiplier * powerMultiplier(caster, spell, context)));
        return new SpellHandlers.ImpactResult(true, false);
    }

    // The bonus damage is dealt by a helper spell, modifiers usually name Army's Paeon itself.
    private static float powerMultiplier(LivingEntity caster, RegistryEntry<Spell> spell, SpellExecution.ImpactContext context) {
        var damage = new Spell.Impact();
        damage.action = new Spell.Impact.Action();
        damage.action.type = Spell.Impact.Action.Type.DAMAGE;
        var modifiers = new LinkedHashSet<>(SpellModifiers.ofImpact(caster, spell, damage, context.chargeModifier()));
        SpellRegistry.from(caster.getWorld()).getEntry(ARMYS_PAEON).ifPresent(song ->
                modifiers.addAll(SpellModifiers.ofImpact(caster, song, damage, null)));
        var multiplier = 1F;
        for (var modifier : modifiers) {
            if (modifier.power_modifier != null) {
                multiplier += modifier.power_modifier.power_multiplier;
            }
        }
        return Math.max(0F, multiplier);
    }
}
