package me.pajic.rearm.extension;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.Set;

public interface AttributeOverrideHolder {
	int rearm$getAttributeOverrideGeneration();
	void rearm$setAttributeOverrideGeneration(int generation);
	Set<Holder<Attribute>> rearm$getOverriddenAttributes();
	void rearm$setOverriddenAttributes(Set<Holder<Attribute>> attributes);
}
