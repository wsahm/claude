package com.sunsheen.mom.generate.test;

import com.sunsheen.mom.generate.strategy.MaterialCodeStrategy;
import com.sunsheen.mom.generate.strategy.impl.code.SceneUnitCodeStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class CodeTest {

    @Autowired
    @Qualifier("scene")
    MaterialCodeStrategy materialCodeStrategy;

    @Autowired
    @Qualifier("scene-unit")
    MaterialCodeStrategy sceneUnitCodeStrategy;


    /**
     * 获取物质编码
     */
    @Test
    public void getSceneCode() {
//        String code = materialCodeStrategy.getCode();
        String code = materialCodeStrategy.update("CJ.0.0000.0000.0000.0.0000.0000.0.0000.RIYC", "ZY.P.CDSX.SCYX.DYGL", "L.AOXX");
        System.out.println(code);
    }

    public static void main(String[] args) {
        SceneUnitCodeStrategy strategy = new SceneUnitCodeStrategy();
        String code = strategy.update("DY.0.0000.0000.0000.0.0000.0000.0.0000.YZUR.DX.D.FMEE.AYUI",
                "CJ.S.0000.JHYX.ZXGL.0.0000.0000.D.FMEE.YZUR");
        System.out.println(code);
        System.out.println("DY.0.0000.0000.0000.0.0000.0000.0.0000.YZUR.DX.D.FMEE.AYUI");
//        String scene = "CJ.S.0000.JHYX.ZXGL.0.0000.0000.D.FMEE.YZUR";
//        System.out.println(scene.substring(32, 38));
    }

    @Test
    public void getSceneUnitCode() {
        String code = sceneUnitCodeStrategy.update("DY.0.0000.0000.0000.0.0000.0000.0.0000.YZUR.DX.D.FMEE.AYUI", "CJ.S.0000.JHYX.ZXGL.0.0000.0000.D.FMEE.YZUR", "DX.D.FMEE");
        System.out.println(code);
    }
}
