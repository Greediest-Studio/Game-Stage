package com.smd.gamestages.integration.crafttweaker.stages.type;

import com.smd.gamestages.integration.tconstruct.TinkerStagesCrT;
import com.smd.gamestages.integration.crafttweaker.stages.type.enums.TinkerType;

public class TypeTinker extends TypeBase<String> {
    private TinkerType tinkerType;

    public TypeTinker(TinkerType tinkerType, String value) {
        super(value);

        this.tinkerType = tinkerType;
    }

    @Override
    public void build(String stageName) {
        switch (tinkerType) {
            case MATERIAL:
                TinkerStagesCrT.addMaterialStage(stageName, getValue());
                break;
            case MODIFIER:
                TinkerStagesCrT.addModifierStage(stageName, getValue());
                break;
            case TOOL:
                TinkerStagesCrT.addToolTypeStage(stageName, getValue());
                break;
        }
    }
}
