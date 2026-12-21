package com.smd.gctstages.core.itemstages;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ItemNameIndexTest {
    @Test void preservesWildcardAndTagDirection() {
        int wildcard = OreDictionary.WILDCARD_VALUE;
        assertTrue(ItemNameIndex.matches(wildcard, null, 3, null));
        assertTrue(ItemNameIndex.matches(3, null, wildcard, new NBTTagCompound()));
        assertFalse(ItemNameIndex.matches(2, null, 3, null));
        NBTTagCompound query = new NBTTagCompound();
        query.setString("stage", "test");
        NBTTagCompound rule = query.copy();
        rule.setInteger("level", 2);
        assertFalse(ItemNameIndex.matches(3, rule, 3, null));
        assertFalse(ItemNameIndex.matches(3, null, 3, query));
        assertTrue(ItemNameIndex.matches(3, rule, 3, query));
        assertFalse(ItemNameIndex.matches(3, query, 3, rule));
    }
}
