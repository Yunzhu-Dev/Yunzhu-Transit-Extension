package top.xfunny.mod.lift;

import top.xfunny.mod.block.*;

/** Dot displays only: each fixture uses the same format and car count as its renderer. */
public final class LiftDotMatrixFixtures {
    private LiftDotMatrixFixtures() { }

    public static String fontModel(Object entity) {
        Class<?> type = entity.getClass().getEnclosingClass();
        return ScopedDotFonts.model(type == null ? entity.getClass().getSimpleName() : type.getSimpleName());
    }

    public static LiftDotMatrixProfile profile(Object entity) {
        if (entity instanceof HitachiButtonPAFC.BlockEntity
                || entity instanceof HitachiGHI675Screen1Even.BlockEntity
                || entity instanceof HitachiGHI675Screen1Odd.BlockEntity
                || entity instanceof HitachiVIB181AButton.BlockEntity
                || entity instanceof HitachiVIB221ButtonDotMatrix.BlockEntity
                || entity instanceof HitachiVIB320ButtonDotMatrix.BlockEntity
                || entity instanceof HitachiVIB322ButtonDotMatrix.BlockEntity
                || entity instanceof HitachiVIB325ButtonDotMatrix.BlockEntity
                || entity instanceof HitachiVIB628Button.BlockEntity
                || entity instanceof HitachiVIB658Button.BlockEntity
                || entity instanceof HitachiVIB663Button.BlockEntity
                || entity instanceof HitachiVIB673Button.BlockEntity) return LiftDotMatrixProfile.PAFC;
        if (entity instanceof MitsubishiButtonSHT.BlockEntity
                || entity instanceof MitsubishiGPS3Button1.BlockEntity
                || entity instanceof MitsubishiGPS3Button2.BlockEntity
                || entity instanceof MitsubishiGPS3Screen1Even.BlockEntity
                || entity instanceof MitsubishiGPS3Screen1Odd.BlockEntity
                || entity instanceof MitsubishiGPSButton1.BlockEntity
                || entity instanceof MitsubishiMaxiezButton1Gold.BlockEntity
                || entity instanceof MitsubishiMaxiezButton1Silver.BlockEntity
                || entity instanceof MitsubishiMaxiezButton2.BlockEntity
                || entity instanceof MitsubishiMaxiezButton3.BlockEntity
                || entity instanceof MitsubishiNexWayButton1.BlockEntity
                || entity instanceof MitsubishiNexWayButton2.BlockEntity
                || entity instanceof MitsubishiNexWayButton3.BlockEntity
                || entity instanceof MitsubishiNexWayButton4.BlockEntity
                || entity instanceof MitsubishiNexWayButton5.BlockEntity
                || entity instanceof MitsubishiNexWayScreen1Even.BlockEntity
                || entity instanceof MitsubishiNexWayScreen1Odd.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3Even.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3Odd.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3WideEven.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3WideOdd.BlockEntity
                || entity instanceof ShanghaiMitsubishiLehy3Button4.BlockEntity
                || entity instanceof ShanghaiMitsubishiNexWayCRButton1.BlockEntity) return LiftDotMatrixProfile.MITSUBISHI_C730N;
        if (entity instanceof HitachiB85Button2.BlockEntity
                || entity instanceof HitachiB89Button2.BlockEntity
                || entity instanceof HitachiB89Screen1HorizontalOdd.BlockEntity
                || entity instanceof HitachiB89Screen1HorizontalEven.BlockEntity
                || entity instanceof HitachiB89Screen1VerticalOdd.BlockEntity
                || entity instanceof HitachiB89Screen1VerticalEven.BlockEntity) return LiftDotMatrixProfile.HITACHI_MODERN;
        return null;
    }

    public static int displayCount(Object entity) {
        if (entity instanceof HitachiB89Screen1HorizontalOdd.BlockEntity
                || entity instanceof HitachiB89Screen1HorizontalEven.BlockEntity
                || entity instanceof HitachiB89Screen1VerticalOdd.BlockEntity
                || entity instanceof HitachiB89Screen1VerticalEven.BlockEntity
                || entity instanceof HitachiGHI675Screen1Even.BlockEntity
                || entity instanceof HitachiGHI675Screen1Odd.BlockEntity
                || entity instanceof MitsubishiGPS3Screen1Even.BlockEntity
                || entity instanceof MitsubishiGPS3Screen1Odd.BlockEntity
                || entity instanceof MitsubishiNexWayScreen1Even.BlockEntity
                || entity instanceof MitsubishiNexWayScreen1Odd.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3Even.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3Odd.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3WideEven.BlockEntity
                || entity instanceof MitsubishiNexWayScreen3WideOdd.BlockEntity) return 1;
        return 2;
    }
}
