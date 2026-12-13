package com.senzhi.module.idt.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;

import com.senzhi.module.idt.constant.IdtConst;

/**
 * 临时候选池：M2 的 SpeciesService 尚未交付时使用的内置名录。
 * speciesId 一律为空，因此结果暂时不能跳转图鉴；M2 提供“按类别列出已发布物种”的只读方法后，
 * 以调用该方法的实现替换本类。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
@Component("idtSpeciesProvider")
public class PresetIdtSpeciesProvider implements IdtSpeciesProvider {

    private static final List<IdtSpeciesRef> ANIMALS = Collections.unmodifiableList(build(new String[][] {
        {"灰喜鹊", "Cyanopica cyanus"},
        {"大斑啄木鸟", "Dendrocopos major"},
        {"麻雀", "Passer montanus"},
        {"绿头鸭", "Anas platyrhynchos"},
        {"戴胜", "Upupa epops"},
        {"红隼", "Falco tinnunculus"},
        {"白头鹎", "Pycnonotus sinensis"},
        {"东北刺猬", "Erinaceus amurensis"},
        {"黄鼬", "Mustela sibirica"},
        {"北松鼠", "Sciurus vulgaris"}
    }));

    private static final List<IdtSpeciesRef> PLANTS = Collections.unmodifiableList(build(new String[][] {
        {"银杏", "Ginkgo biloba"},
        {"油松", "Pinus tabuliformis"},
        {"白皮松", "Pinus bungeana"},
        {"侧柏", "Platycladus orientalis"},
        {"毛白杨", "Populus tomentosa"},
        {"垂柳", "Salix babylonica"},
        {"元宝枫", "Acer truncatum"},
        {"紫丁香", "Syringa oblata"},
        {"玉兰", "Yulania denudata"},
        {"荷花", "Nelumbo nucifera"}
    }));

    @Override
    public List<IdtSpeciesRef> listByCategory(String category) {
        if (IdtConst.CATEGORY_ANIMAL.equals(category)) {
            return ANIMALS;
        }
        if (IdtConst.CATEGORY_PLANT.equals(category)) {
            return PLANTS;
        }
        return new ArrayList<IdtSpeciesRef>();
    }

    private static List<IdtSpeciesRef> build(String[][] rows) {
        List<IdtSpeciesRef> list = new ArrayList<IdtSpeciesRef>();
        for (int i = 0; i < rows.length; i++) {
            list.add(new IdtSpeciesRef(null, rows[i][0], rows[i][1]));
        }
        return list;
    }
}
