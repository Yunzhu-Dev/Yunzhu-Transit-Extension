package top.xfunny.mixin;

import org.mtr.core.data.Lift;
import org.mtr.mapping.holder.ClickableWidget;
import org.mtr.mapping.holder.Text;
import org.mtr.mapping.mapper.ButtonWidgetExtension;
import org.mtr.mapping.mapper.CheckboxWidgetExtension;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.GuiDrawing;
import org.mtr.mapping.mapper.TextHelper;
import org.mtr.mapping.mapper.TextFieldWidgetExtension;
import org.mtr.mapping.tool.TextCase;
import org.mtr.mod.data.IGui;
import org.mtr.mod.generated.lang.TranslationProvider;
import org.mtr.mod.screen.LiftCustomizationScreen;
import org.mtr.mod.screen.MTRScreenBase;
import org.mtr.mod.screen.WidgetShorterSlider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.mod.client.InitClient;
import top.xfunny.mod.client.YteMinecraftClientData;
import top.xfunny.mod.config.YteLiftConfigStore;
import top.xfunny.mod.packet.YtePacketUpdateData;
import top.xfunny.mod.lift.LiftArrivalLanternTriggerMode;
import top.xfunny.mod.lift.LiftArrowMode;
import top.xfunny.mod.lift.LiftDoorButtonLightMode;
import top.xfunny.mod.lift.LiftFloorCancelMode;
import top.xfunny.mod.lift.LiftMotionProfile;
import top.xfunny.mod.lift.LiftServiceMode;

import java.util.Locale;

@Mixin(value = LiftCustomizationScreen.class, remap = false)
public abstract class MixinLiftCustomizationScreen extends MTRScreenBase {

    @Shadow
    @Final
    private Lift lift;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonHeightMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonHeightAdd;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonWidthMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonWidthAdd;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonDepthMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonDepthAdd;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetXMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetXAdd;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetYMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetYAdd;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetZMinus;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonOffsetZAdd;

    @Shadow
    @Final
    private CheckboxWidgetExtension buttonIsDoubleSided;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonLiftStyle;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonRotateAnticlockwise;

    @Shadow
    @Final
    private ButtonWidgetExtension buttonRotateClockwise;

    @Unique
    private WidgetShorterSlider yte$sliderSpeed;

    @Unique
    private WidgetShorterSlider yte$sliderAcceleration;

    @Unique private WidgetShorterSlider yte$sliderDownSpeed;
    @Unique private WidgetShorterSlider yte$sliderDownAcceleration;

    @Unique private WidgetShorterSlider yte$sliderAdoDistance;
    @Unique private WidgetShorterSlider yte$sliderDoorOpenDelay;
    @Unique private WidgetShorterSlider yte$sliderLevellingDistance;
    @Unique private WidgetShorterSlider yte$sliderLevellingSpeed;
    @Unique private ButtonWidgetExtension yte$professionalModeButton;
    @Unique private ButtonWidgetExtension yte$directionLinkButton;
    @Unique private ButtonWidgetExtension yte$motionProfileButton;
    @Unique private ButtonWidgetExtension yte$arrowModeButton;
    @Unique private ButtonWidgetExtension yte$doorHoldButton;
    @Unique private ButtonWidgetExtension yte$doorButtonLightModeButton;
    @Unique private ButtonWidgetExtension yte$floorCancelModeButton;
    /* 到站灯触发配置已从门控页签隐藏（计划弃用，配置值仍保留读写）。
    @Unique private ButtonWidgetExtension yte$arrivalLanternTriggerModeButton;
    */
    @Unique private ButtonWidgetExtension yte$serviceModeButton;
    @Unique private TextFieldWidgetExtension yte$speedField;
    @Unique private TextFieldWidgetExtension yte$accelerationField;
    @Unique private TextFieldWidgetExtension yte$downSpeedField;
    @Unique private TextFieldWidgetExtension yte$downAccelerationField;
    @Unique private TextFieldWidgetExtension yte$adoDistanceField;
    @Unique private TextFieldWidgetExtension yte$doorOpenDelayField;
    @Unique private TextFieldWidgetExtension yte$levellingDistanceField;
    @Unique private TextFieldWidgetExtension yte$levellingSpeedField;
    @Unique private TextFieldWidgetExtension yte$liftNumberField;

    @Unique
    private static final int SPEED_SLIDER_MAX = 40;

    @Unique
    private static final int ACCEL_SLIDER_MAX = 20;

    @Unique private static final int ADO_DISTANCE_SLIDER_MAX = 30;
    @Unique private static final double DOOR_OPEN_DELAY_STEP_SECONDS = YteLiftConfig.DOOR_OPEN_DELAY_STEP_MILLIS / 1000.0;
    @Unique private static final int LEVELLING_DISTANCE_SLIDER_MAX = 20;
    @Unique private static final int LEVELLING_SPEED_SLIDER_MAX = 20;
    @Unique private static boolean yte$professionalMode;

    @Unique
    private double yte$lastSentSpeed = -1;

    @Unique
    private double yte$lastSentAccel = -1;
    @Unique private double yte$lastSentDownSpeed = -1;
    @Unique private double yte$lastSentDownAccel = -1;
    @Unique private boolean yte$directionParametersLinked = true;
    @Unique private boolean yte$lastSentDirectionParametersLinked = true;
    @Unique private LiftMotionProfile yte$motionProfile = LiftMotionProfile.STANDARD;
    @Unique private LiftMotionProfile yte$lastSentMotionProfile = LiftMotionProfile.STANDARD;
    @Unique private LiftArrowMode yte$arrowMode = LiftArrowMode.STANDARD;
    @Unique private LiftArrowMode yte$lastSentArrowMode = LiftArrowMode.STANDARD;
    @Unique private boolean yte$doorHoldEnabled;
    @Unique private boolean yte$lastSentDoorHoldEnabled;
    @Unique private LiftDoorButtonLightMode yte$doorButtonLightMode = LiftDoorButtonLightMode.MOMENTARY;
    @Unique private LiftDoorButtonLightMode yte$lastSentDoorButtonLightMode = LiftDoorButtonLightMode.MOMENTARY;
    @Unique private LiftFloorCancelMode yte$floorCancelMode = LiftFloorCancelMode.DOUBLE_CLICK;
    @Unique private LiftFloorCancelMode yte$lastSentFloorCancelMode = LiftFloorCancelMode.DOUBLE_CLICK;
    @Unique private LiftArrivalLanternTriggerMode yte$arrivalLanternTriggerMode = LiftArrivalLanternTriggerMode.DECELERATION;
    @Unique private LiftArrivalLanternTriggerMode yte$lastSentArrivalLanternTriggerMode = LiftArrivalLanternTriggerMode.DECELERATION;
    @Unique private LiftServiceMode yte$serviceMode = LiftServiceMode.NORMAL;
    @Unique private LiftServiceMode yte$lastSentServiceMode = LiftServiceMode.NORMAL;
    @Unique private String yte$liftNumber = "";
    @Unique private String yte$lastSentLiftNumber = "";
    @Unique private double yte$lastSentAdoDistance = -1;
    @Unique private double yte$lastSentDoorOpenDelaySeconds;
    @Unique private int yte$doorOpenDelaySliderAnchor;
    @Unique private double yte$lastSentLevellingDistance = -1;
    @Unique private double yte$lastSentLevellingSpeed = -1;
    @Unique private final double[] yte$easyModeValues = new double[7];
    @Unique private final int[] yte$easyModeSliderAnchors = new int[7];
    @Unique private final boolean[] yte$easyModeSliderTouched = new boolean[7];

    // 标签页
    @Unique private static final int TAB_BASE = 0;
    @Unique private static final int TAB_MOTION = 1;
    @Unique private static final int TAB_LEVEL = 2;
    @Unique private static final int TAB_DOOR = 3;
    @Unique private static final int TAB_COUNT = 4;
    @Unique private static final int PANEL_BACKGROUND = 0xD9121212;
    @Unique private int yte$activeTab = TAB_BASE;
    @Unique private int yte$scrollOffset;
    @Unique private ButtonWidgetExtension yte$tabSizeButton;
    @Unique private ButtonWidgetExtension yte$tabMotionButton;
    @Unique private ButtonWidgetExtension yte$tabLevelButton;
    @Unique private ButtonWidgetExtension yte$tabDoorButton;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onConstructed(Lift liftParam, CallbackInfo ci) {
        final long liftId = liftParam.getId();
        final YteLiftConfig config = YteMinecraftClientData.getInstance().getConfig(liftId);

        final double currentSpeed = config != null ? config.getUpSpeed() : YteLiftConfig.DEFAULT_SPEED;
        final double currentDownSpeed = config != null ? config.getDownSpeed() : currentSpeed;
        final double currentAccel = config != null ? config.getUpAcceleration() : YteLiftConfig.DEFAULT_ACCELERATION;
        final double currentDownAccel = config != null ? config.getDownAcceleration() : currentAccel;
        yte$directionParametersLinked = config == null || config.areDirectionParametersLinked();
        yte$motionProfile = config == null ? LiftMotionProfile.STANDARD : config.getMotionProfile();
        yte$arrowMode = config == null ? LiftArrowMode.STANDARD : config.getArrowMode();
        yte$doorHoldEnabled = config != null && config.isDoorHoldEnabled();
        yte$doorButtonLightMode = config == null ? LiftDoorButtonLightMode.MOMENTARY : config.getDoorButtonLightMode();
        yte$floorCancelMode = config == null ? LiftFloorCancelMode.DOUBLE_CLICK : config.getFloorCancelMode();
        yte$arrivalLanternTriggerMode = config == null
                ? LiftArrivalLanternTriggerMode.DECELERATION : config.getArrivalLanternTriggerMode();
        yte$serviceMode = config == null ? LiftServiceMode.NORMAL : config.getServiceMode();
        yte$liftNumber = config == null ? "" : config.getLiftNumber();
        final double currentAdoDistance = config != null ? config.getAdoDistance() : YteLiftConfig.DEFAULT_ADO_DISTANCE;
        final double currentLevellingDistance = config != null ? config.getLevellingDistance() : YteLiftConfig.DEFAULT_LEVELLING_DISTANCE;
        final double currentLevellingSpeed = config != null ? config.getLevellingSpeed() : YteLiftConfig.DEFAULT_LEVELLING_SPEED;

        // 不显示内置值文字，由 render 手绘
        yte$sliderSpeed = new WidgetShorterSlider(0, 60, SPEED_SLIDER_MAX,
                value -> "", null);
        yte$sliderSpeed.setValue(speedToValue(currentSpeed));

        yte$sliderAcceleration = new WidgetShorterSlider(0, 60, ACCEL_SLIDER_MAX,
                value -> "", null);
        yte$sliderAcceleration.setValue(accelToValue(currentAccel));

        yte$sliderDownSpeed = new WidgetShorterSlider(0, 60, SPEED_SLIDER_MAX, value -> "", null);
        yte$sliderDownSpeed.setValue(speedToValue(currentDownSpeed));
        yte$sliderDownAcceleration = new WidgetShorterSlider(0, 60, ACCEL_SLIDER_MAX, value -> "", null);
        yte$sliderDownAcceleration.setValue(accelToValue(currentDownAccel));

        yte$sliderAdoDistance = new WidgetShorterSlider(0, 60, ADO_DISTANCE_SLIDER_MAX,
                value -> "", null);
        yte$sliderAdoDistance.setValue(adoDistanceToValue(currentAdoDistance));

        yte$lastSentDoorOpenDelaySeconds = config == null ? 0 : config.getDoorOpenDelaySeconds();
        yte$sliderDoorOpenDelay = new WidgetShorterSlider(0, 60, YteLiftConfig.MAX_DOOR_OPEN_DELAY_STEPS,
                value -> "", null);
        yte$setDoorOpenDelaySlider(yte$lastSentDoorOpenDelaySeconds);

        yte$sliderLevellingDistance = new WidgetShorterSlider(0, 60, LEVELLING_DISTANCE_SLIDER_MAX,
                value -> "", null);
        yte$sliderLevellingDistance.setValue(levellingDistanceToValue(currentLevellingDistance));

        yte$sliderLevellingSpeed = new WidgetShorterSlider(0, 60, LEVELLING_SPEED_SLIDER_MAX,
                value -> "", null);
        yte$sliderLevellingSpeed.setValue(levellingSpeedToValue(currentLevellingSpeed));

        yte$setEasyModeValues(currentSpeed, currentDownSpeed, currentAccel, currentDownAccel,
                currentAdoDistance, currentLevellingDistance, currentLevellingSpeed);

        yte$professionalModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleProfessionalMode());
        yte$directionLinkButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleDirectionParametersLinked());
        yte$motionProfileButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleMotionProfile());
        yte$arrowModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$cycleArrowMode());
        yte$doorHoldButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleDoorHold());
        yte$doorButtonLightModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleDoorButtonLightMode());
        yte$floorCancelModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleFloorCancelMode());
        /* 到站灯触发配置按钮已隐藏。
        yte$arrivalLanternTriggerModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleArrivalLanternTriggerMode());
        */
        yte$serviceModeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.literal(""), button -> yte$toggleServiceMode());

        yte$tabSizeButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.translatable("gui.yte.lift_tab_base"), button -> yte$onSelectTab(TAB_BASE));
        yte$tabMotionButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.translatable("gui.yte.lift_tab_motion"), button -> yte$onSelectTab(TAB_MOTION));
        yte$tabLevelButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.translatable("gui.yte.lift_tab_level"), button -> yte$onSelectTab(TAB_LEVEL));
        yte$tabDoorButton = new ButtonWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE,
                TextHelper.translatable("gui.yte.lift_tab_door"), button -> yte$onSelectTab(TAB_DOOR));

        yte$speedField = yte$createNumberField(currentSpeed);
        yte$accelerationField = yte$createNumberField(currentAccel);
        yte$downSpeedField = yte$createNumberField(currentDownSpeed);
        yte$downAccelerationField = yte$createNumberField(currentDownAccel);
        yte$adoDistanceField = yte$createNumberField(currentAdoDistance);
        yte$doorOpenDelayField = yte$createNumberField(yte$lastSentDoorOpenDelaySeconds);
        yte$levellingDistanceField = yte$createNumberField(currentLevellingDistance);
        yte$levellingSpeedField = yte$createNumberField(currentLevellingSpeed);
        yte$liftNumberField = yte$createLiftNumberField();
        yte$liftNumberField.setText2(yte$liftNumber);

        yte$lastSentSpeed = currentSpeed;
        yte$lastSentAccel = currentAccel;
        yte$lastSentDownSpeed = currentDownSpeed;
        yte$lastSentDownAccel = currentDownAccel;
        yte$lastSentDirectionParametersLinked = yte$directionParametersLinked;
        yte$lastSentMotionProfile = yte$motionProfile;
        yte$lastSentArrowMode = yte$arrowMode;
        yte$lastSentAdoDistance = currentAdoDistance;
        yte$lastSentLevellingDistance = currentLevellingDistance;
        yte$lastSentLevellingSpeed = currentLevellingSpeed;
        yte$lastSentDoorHoldEnabled = yte$doorHoldEnabled;
        yte$lastSentDoorButtonLightMode = yte$doorButtonLightMode;
        yte$lastSentFloorCancelMode = yte$floorCancelMode;
        yte$lastSentArrivalLanternTriggerMode = yte$arrivalLanternTriggerMode;
        yte$lastSentServiceMode = yte$serviceMode;
        yte$lastSentLiftNumber = yte$liftNumber;
    }

    @Inject(method = "init2", at = @At("TAIL"))
    private void onInit2(CallbackInfo ci) {
        // 顶部标签栏：均分整个面板宽度
        final int tabWidth = IGui.PANEL_WIDTH / TAB_COUNT;
        yte$tabSizeButton.setX2(0);
        yte$tabSizeButton.setY2(0);
        yte$tabSizeButton.setWidth2(tabWidth);
        yte$tabMotionButton.setX2(tabWidth);
        yte$tabMotionButton.setY2(0);
        yte$tabMotionButton.setWidth2(tabWidth);
        yte$tabLevelButton.setX2(tabWidth * 2);
        yte$tabLevelButton.setY2(0);
        yte$tabLevelButton.setWidth2(tabWidth);
        yte$tabDoorButton.setX2(tabWidth * 3);
        yte$tabDoorButton.setY2(0);
        yte$tabDoorButton.setWidth2(IGui.PANEL_WIDTH - tabWidth * 3);

        addChild(new ClickableWidget(yte$tabSizeButton));
        addChild(new ClickableWidget(yte$tabMotionButton));
        addChild(new ClickableWidget(yte$tabLevelButton));
        addChild(new ClickableWidget(yte$tabDoorButton));

        addChild(new ClickableWidget(yte$professionalModeButton));
        addChild(new ClickableWidget(yte$directionLinkButton));
        addChild(new ClickableWidget(yte$motionProfileButton));
        addChild(new ClickableWidget(yte$arrowModeButton));
        addChild(new ClickableWidget(yte$doorHoldButton));
        addChild(new ClickableWidget(yte$doorButtonLightModeButton));
        addChild(new ClickableWidget(yte$floorCancelModeButton));
        /* 到站灯触发配置按钮已隐藏。
        addChild(new ClickableWidget(yte$arrivalLanternTriggerModeButton));
        */
        addChild(new ClickableWidget(yte$serviceModeButton));
        addChild(new ClickableWidget(yte$sliderSpeed));
        addChild(new ClickableWidget(yte$sliderAcceleration));
        addChild(new ClickableWidget(yte$sliderDownSpeed));
        addChild(new ClickableWidget(yte$sliderDownAcceleration));
        addChild(new ClickableWidget(yte$sliderAdoDistance));
        addChild(new ClickableWidget(yte$sliderDoorOpenDelay));
        addChild(new ClickableWidget(yte$sliderLevellingDistance));
        addChild(new ClickableWidget(yte$sliderLevellingSpeed));

        addChild(new ClickableWidget(yte$speedField));
        addChild(new ClickableWidget(yte$accelerationField));
        addChild(new ClickableWidget(yte$downSpeedField));
        addChild(new ClickableWidget(yte$downAccelerationField));
        addChild(new ClickableWidget(yte$adoDistanceField));
        addChild(new ClickableWidget(yte$doorOpenDelayField));
        addChild(new ClickableWidget(yte$levellingDistanceField));
        addChild(new ClickableWidget(yte$levellingSpeedField));
        addChild(new ClickableWidget(yte$liftNumberField));

        // 文本框会在界面初始化生命周期里被重建，挂载后恢复可见文本
        yte$syncFieldsFromValues(yte$lastSentSpeed, yte$lastSentDownSpeed, yte$lastSentAccel, yte$lastSentDownAccel, yte$lastSentAdoDistance,
                yte$lastSentLevellingDistance, yte$lastSentLevellingSpeed);
        yte$liftNumberField.setText2(yte$liftNumber);

        yte$activeTab = TAB_BASE;
        yte$doorOpenDelayField.setText2(Double.toString(yte$lastSentDoorOpenDelaySeconds));
        yte$onSelectTab(TAB_BASE);
    }

    @Override
    public void render(GraphicsHolder graphicsHolder, int mouseX, int mouseY, float delta) {
        // 半透明侧边栏背景，保留世界可见，方便边看边调
        final GuiDrawing guiDrawing = new GuiDrawing(graphicsHolder);
        guiDrawing.beginDrawingRectangle();
        guiDrawing.drawRectangle(0, 0, IGui.PANEL_WIDTH, getHeightMapped(), PANEL_BACKGROUND);
        guiDrawing.finishDrawingRectangle();

        //renderBackground(graphicsHolder);

        final double[] values = yte$computeCurrentValues();
        final boolean delayEnabled = values[4] == 0;
        final double doorOpenDelaySeconds = yte$getDoorOpenDelaySeconds(delayEnabled);
        yte$sliderDoorOpenDelay.active = delayEnabled;
        yte$doorOpenDelayField.setEditable2(delayEnabled);
        if (yte$professionalMode && (!delayEnabled || !yte$doorOpenDelayField.isFocused2())) {
            final String delayText = Double.toString(doorOpenDelaySeconds);
            if (!delayText.equals(yte$doorOpenDelayField.getText2())) {
                yte$doorOpenDelayField.setText2(delayText);
            }
        }

        // 无需 scissor 反射：所有行与控件均按可视区 [SQUARE_SIZE, contentBottom] 整行显隐裁剪
        super.render(graphicsHolder, mouseX, mouseY, delta);
        yte$drawScrollbar(graphicsHolder);
        yte$drawTabLabels(graphicsHolder, values, doorOpenDelaySeconds);

        yte$syncValuesToServer(values, doorOpenDelaySeconds);
    }

    @Unique
    private void yte$onSelectTab(int tab) {
        yte$activeTab = tab;
        yte$tabSizeButton.active = tab != TAB_BASE;
        yte$tabMotionButton.active = tab != TAB_MOTION;
        yte$tabLevelButton.active = tab != TAB_LEVEL;
        yte$tabDoorButton.active = tab != TAB_DOOR;
        yte$scrollOffset = 0;
        yte$layoutContent();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$layoutContent() {
        yte$clampScroll();

        // 全局 footer：专业模式开关常驻底部（切换输入方式，作用于运行/平层标签）
        yte$professionalModeButton.setX2(0);
        yte$professionalModeButton.setY2(getHeightMapped() - IGui.SQUARE_SIZE);
        yte$professionalModeButton.setWidth2(IGui.PANEL_WIDTH);

        switch (yte$activeTab) {
            case TAB_BASE:
                yte$positionField(yte$liftNumberField, 2);
                yte$positionMinusPlus(buttonHeightMinus, buttonHeightAdd, 4);
                yte$positionMinusPlus(buttonWidthMinus, buttonWidthAdd, 5);
                yte$positionMinusPlus(buttonDepthMinus, buttonDepthAdd, 6);
                yte$positionMinusPlus(buttonOffsetXMinus, buttonOffsetXAdd, 7);
                yte$positionMinusPlus(buttonOffsetYMinus, buttonOffsetYAdd, 8);
                yte$positionMinusPlus(buttonOffsetZMinus, buttonOffsetZAdd, 9);
                yte$positionFullWidth(buttonIsDoubleSided, 11);
                yte$positionFullWidth(buttonLiftStyle, 12);
                yte$positionFullWidth(buttonRotateAnticlockwise, 13);
                yte$positionFullWidth(buttonRotateClockwise, 14);
                break;
            case TAB_MOTION:
                yte$positionFullWidth(yte$directionLinkButton, 1);
                yte$positionFullWidth(yte$motionProfileButton, 2);
                yte$positionFullWidth(yte$arrowModeButton, 3);
                yte$positionSlider(yte$sliderSpeed, 5);
                yte$positionField(yte$speedField, 5);
                yte$positionSlider(yte$sliderAcceleration, 7);
                yte$positionField(yte$accelerationField, 7);
                yte$positionSlider(yte$sliderDownSpeed, 9);
                yte$positionField(yte$downSpeedField, 9);
                yte$positionSlider(yte$sliderDownAcceleration, 11);
                yte$positionField(yte$downAccelerationField, 11);
                break;
            case TAB_LEVEL:
                yte$positionSlider(yte$sliderAdoDistance, 2);
                yte$positionField(yte$adoDistanceField, 2);
                yte$positionSlider(yte$sliderDoorOpenDelay, 4);
                yte$positionField(yte$doorOpenDelayField, 4);
                yte$positionSlider(yte$sliderLevellingDistance, 6);
                yte$positionField(yte$levellingDistanceField, 6);
                yte$positionSlider(yte$sliderLevellingSpeed, 8);
                yte$positionField(yte$levellingSpeedField, 8);
                break;
            case TAB_DOOR:
                yte$positionFullWidth(yte$doorHoldButton, 1);
                yte$positionFullWidth(yte$doorButtonLightModeButton, 2);
                yte$positionFullWidth(yte$floorCancelModeButton, 3);
                /* 到站灯触发配置按钮已隐藏，服务模式上移一行。
                yte$positionFullWidth(yte$arrivalLanternTriggerModeButton, 4);
                */
                yte$positionFullWidth(yte$serviceModeButton, 4);
                break;
            default:
                break;
        }
    }

    @Unique
    private int yte$contentY(int row) {
        return IGui.SQUARE_SIZE * row - yte$scrollOffset;
    }

    @Unique
    private boolean yte$isRowVisible(int row) {
        final int y = yte$contentY(row);
        return y >= IGui.SQUARE_SIZE && y + IGui.SQUARE_SIZE <= yte$getContentBottom();
    }

    @Unique
    private int yte$getContentBottom() {
        return (yte$activeTab == TAB_MOTION || yte$activeTab == TAB_LEVEL)
                ? getHeightMapped() - IGui.SQUARE_SIZE
                : getHeightMapped();
    }

    @Unique
    private int yte$getMaxVisibleRow() {
        switch (yte$activeTab) {
            case TAB_BASE:
                return 14;
            case TAB_MOTION:
                return yte$directionParametersLinked ? 7 : 11;
            case TAB_LEVEL:
                return 8;
            case TAB_DOOR:
                return 4;
            default:
                return 1;
        }
    }

    @Unique
    private int yte$getMaxScroll() {
        final int visibleRows = Math.max(1, (yte$getContentBottom() - IGui.SQUARE_SIZE) / IGui.SQUARE_SIZE);
        return Math.max(0, (yte$getMaxVisibleRow() - visibleRows) * IGui.SQUARE_SIZE);
    }

    @Unique
    private void yte$clampScroll() {
        final int maxScroll = yte$getMaxScroll();
        final int aligned = (yte$scrollOffset / IGui.SQUARE_SIZE) * IGui.SQUARE_SIZE;
        yte$scrollOffset = Math.max(0, Math.min(aligned, maxScroll));
    }

    @Unique
    private void yte$drawScrollbar(GraphicsHolder graphicsHolder) {
        final int maxScroll = yte$getMaxScroll();
        if (maxScroll <= 0) {
            return;
        }
        final int contentTop = IGui.SQUARE_SIZE;
        final int contentBottom = yte$getContentBottom();
        final int trackHeight = contentBottom - contentTop;
        final int thumbHeight = Math.max(16, trackHeight * trackHeight / Math.max(1, trackHeight + maxScroll));
        final int thumbY = contentTop + (int) Math.round((double) yte$scrollOffset / maxScroll * (trackHeight - thumbHeight));
        final GuiDrawing guiDrawing = new GuiDrawing(graphicsHolder);
        guiDrawing.beginDrawingRectangle();
        guiDrawing.drawRectangle(IGui.PANEL_WIDTH - 4, contentTop, IGui.PANEL_WIDTH, contentBottom, 0x33000000);
        guiDrawing.drawRectangle(IGui.PANEL_WIDTH - 4, thumbY, IGui.PANEL_WIDTH, thumbY + thumbHeight, 0x99AAAAAA);
        guiDrawing.finishDrawingRectangle();
    }

    @Override
    public boolean mouseScrolled2(double mouseX, double mouseY, double amount) {
        if (mouseX <= IGui.PANEL_WIDTH) {
            final int maxScroll = yte$getMaxScroll();
            if (maxScroll > 0) {
                final int step = amount > 0 ? -IGui.SQUARE_SIZE : amount < 0 ? IGui.SQUARE_SIZE : 0;
                yte$scrollOffset = Math.max(0, Math.min(maxScroll, yte$scrollOffset + step));
                yte$layoutContent();
                yte$updateModeWidgets();
                return true;
            }
        }
        return super.mouseScrolled2(mouseX, mouseY, amount);
    }

    @Unique
    private void yte$drawTabLabels(GraphicsHolder graphicsHolder, double[] values, double doorOpenDelaySeconds) {
        switch (yte$activeTab) {
            case TAB_BASE:
                if (yte$isRowVisible(1)) {
                    graphicsHolder.drawText(TextHelper.translatable("gui.yte.lift_number"), 0,
                            yte$contentY(1) + IGui.TEXT_PADDING, IGui.ARGB_WHITE, false, GraphicsHolder.getDefaultLight());
                }
                if (yte$isRowVisible(4)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_HEIGHT.getMutableText(lift.getHeight()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(4) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                if (yte$isRowVisible(5)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_WIDTH.getMutableText(lift.getWidth()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(5) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                if (yte$isRowVisible(6)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_DEPTH.getMutableText(lift.getDepth()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(6) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                if (yte$isRowVisible(7)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.GUI_MTR_OFFSET_X.getMutableText(lift.getOffsetX()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(7) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                if (yte$isRowVisible(8)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.GUI_MTR_OFFSET_Y.getMutableText(lift.getOffsetY()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(8) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                if (yte$isRowVisible(9)) {
                    graphicsHolder.drawCenteredText(TranslationProvider.GUI_MTR_OFFSET_Z.getMutableText(lift.getOffsetZ()),
                            IGui.PANEL_WIDTH / 2, yte$contentY(9) + IGui.TEXT_PADDING, IGui.ARGB_WHITE);
                }
                break;
            case TAB_MOTION:
                if (yte$directionParametersLinked) {
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_speed", "gui.yte.lift_speed_value", values[0], 4);
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_acceleration", "gui.yte.lift_acceleration_value", values[2], 6);
                } else {
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_up_speed", "gui.yte.lift_up_speed_value", values[0], 4);
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_up_acceleration", "gui.yte.lift_up_acceleration_value", values[2], 6);
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_down_speed", "gui.yte.lift_down_speed_value", values[1], 8);
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_down_acceleration", "gui.yte.lift_down_acceleration_value", values[3], 10);
                }
                break;
            case TAB_LEVEL:
                yte$drawModeLabel(graphicsHolder, "gui.yte.lift_ado_distance", "gui.yte.lift_ado_distance_value", values[4], 1);
                if (yte$isRowVisible(3)) {
                    graphicsHolder.drawText(TextHelper.translatable(yte$professionalMode
                                    ? "gui.yte.lift_door_open_delay" : "gui.yte.lift_door_open_delay_value",
                                    Double.toString(doorOpenDelaySeconds)), 0,
                            yte$contentY(3) + IGui.TEXT_PADDING,
                            yte$sliderDoorOpenDelay.active ? IGui.ARGB_WHITE : 0xFFAAAAAA, false, GraphicsHolder.getDefaultLight());
                }
                /* Reverse levelling temporarily disabled.
                if (yte$motionProfile == LiftMotionProfile.REVERSE_LEVELLING) {
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_overshoot_distance", "gui.yte.lift_overshoot_distance_value", values[5], 5);
                } else {
                    yte$drawModeLabel(graphicsHolder, "gui.yte.lift_levelling_distance", "gui.yte.lift_levelling_distance_value", values[5], 5);
                }
                */
                yte$drawModeLabel(graphicsHolder, "gui.yte.lift_levelling_distance", "gui.yte.lift_levelling_distance_value", values[5], 5);
                yte$drawModeLabel(graphicsHolder, "gui.yte.lift_levelling_speed", "gui.yte.lift_levelling_speed_value", values[6], 7);
                break;
            case TAB_DOOR:
                break;
            default:
                break;
        }
    }

    @Unique
    private double[] yte$computeCurrentValues() {
        final double upSpeed = yte$professionalMode
                ? yte$parseNumber(yte$speedField, yte$lastSentSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED)
                : yte$getEasyModeValue(0, yte$sliderSpeed, valueToSpeed(yte$sliderSpeed.getIntValue()));
        final double downSpeed = yte$directionParametersLinked ? upSpeed : yte$professionalMode
                ? yte$parseNumber(yte$downSpeedField, yte$lastSentDownSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED)
                : yte$getEasyModeValue(1, yte$sliderDownSpeed, valueToSpeed(yte$sliderDownSpeed.getIntValue()));
        final double upAccel = yte$professionalMode
                ? yte$parseNumber(yte$accelerationField, yte$lastSentAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION)
                : yte$getEasyModeValue(2, yte$sliderAcceleration, valueToAccel(yte$sliderAcceleration.getIntValue()));
        final double downAccel = yte$directionParametersLinked ? upAccel : yte$professionalMode
                ? yte$parseNumber(yte$downAccelerationField, yte$lastSentDownAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION)
                : yte$getEasyModeValue(3, yte$sliderDownAcceleration, valueToAccel(yte$sliderDownAcceleration.getIntValue()));
        final double adoDistance = yte$professionalMode
                ? yte$parseNumber(yte$adoDistanceField, yte$lastSentAdoDistance, YteLiftConfig.MAX_ADO_DISTANCE)
                : yte$getEasyModeValue(4, yte$sliderAdoDistance, valueToAdoDistance(yte$sliderAdoDistance.getIntValue()));
        final double levellingDistance = yte$professionalMode
                ? yte$parseNumber(yte$levellingDistanceField, yte$lastSentLevellingDistance, YteLiftConfig.MAX_LEVELLING_DISTANCE)
                : yte$getEasyModeValue(5, yte$sliderLevellingDistance, valueToLevellingDistance(yte$sliderLevellingDistance.getIntValue()));
        final double levellingSpeed = yte$professionalMode
                ? yte$parseNumber(yte$levellingSpeedField, yte$lastSentLevellingSpeed, YteLiftConfig.MAX_LEVELLING_SPEED)
                : yte$getEasyModeValue(6, yte$sliderLevellingSpeed, valueToLevellingSpeed(yte$sliderLevellingSpeed.getIntValue()));
        return new double[]{upSpeed, downSpeed, upAccel, downAccel, adoDistance, levellingDistance, levellingSpeed};
    }

    @Unique
    private double yte$getDoorOpenDelaySeconds(boolean enabled) {
        if (!enabled) {
            return yte$lastSentDoorOpenDelaySeconds;
        }
        if (yte$professionalMode) {
            return yte$parseNumber(yte$doorOpenDelayField, yte$lastSentDoorOpenDelaySeconds, YteLiftConfig.MAX_DOOR_OPEN_DELAY_SECONDS);
        }
        final int step = yte$sliderDoorOpenDelay.getIntValue();
        return step == yte$doorOpenDelaySliderAnchor ? yte$lastSentDoorOpenDelaySeconds
                : step * (double) YteLiftConfig.DOOR_OPEN_DELAY_STEP_MILLIS / 1000;
    }

    @Unique
    private void yte$setDoorOpenDelaySlider(double seconds) {
        yte$doorOpenDelaySliderAnchor = (int) Math.round(Math.min(YteLiftConfig.MAX_DOOR_OPEN_DELAY_STEPS,
                seconds / DOOR_OPEN_DELAY_STEP_SECONDS));
        yte$sliderDoorOpenDelay.setValue(yte$doorOpenDelaySliderAnchor);
    }

    @Unique
    private void yte$syncValuesToServer(double[] values, double doorOpenDelaySeconds) {
        final double upSpeed = values[0];
        final double downSpeed = values[1];
        final double upAccel = values[2];
        final double downAccel = values[3];
        final double adoDistance = values[4];
        final double levellingDistance = values[5];
        final double levellingSpeed = values[6];
        final String liftNumber = yte$liftNumberField.getText2().trim();

        if (upSpeed != yte$lastSentSpeed || downSpeed != yte$lastSentDownSpeed
                || upAccel != yte$lastSentAccel || downAccel != yte$lastSentDownAccel
                || yte$directionParametersLinked != yte$lastSentDirectionParametersLinked
                || yte$motionProfile != yte$lastSentMotionProfile
                || yte$arrowMode != yte$lastSentArrowMode
                || adoDistance != yte$lastSentAdoDistance || levellingDistance != yte$lastSentLevellingDistance
                || doorOpenDelaySeconds != yte$lastSentDoorOpenDelaySeconds
                || levellingSpeed != yte$lastSentLevellingSpeed
                || yte$doorHoldEnabled != yte$lastSentDoorHoldEnabled
                || yte$doorButtonLightMode != yte$lastSentDoorButtonLightMode
                || yte$floorCancelMode != yte$lastSentFloorCancelMode
                || yte$arrivalLanternTriggerMode != yte$lastSentArrivalLanternTriggerMode
                || yte$serviceMode != yte$lastSentServiceMode
                || !liftNumber.equals(yte$lastSentLiftNumber)) {
            yte$lastSentSpeed = upSpeed;
            yte$lastSentDownSpeed = downSpeed;
            yte$lastSentAccel = upAccel;
            yte$lastSentDownAccel = downAccel;
            yte$lastSentDirectionParametersLinked = yte$directionParametersLinked;
            yte$lastSentMotionProfile = yte$motionProfile;
            yte$lastSentArrowMode = yte$arrowMode;
            yte$lastSentAdoDistance = adoDistance;
            yte$lastSentDoorOpenDelaySeconds = doorOpenDelaySeconds;
            yte$doorOpenDelaySliderAnchor = yte$sliderDoorOpenDelay.getIntValue();
            yte$lastSentLevellingDistance = levellingDistance;
            yte$lastSentLevellingSpeed = levellingSpeed;
            yte$lastSentDoorHoldEnabled = yte$doorHoldEnabled;
            yte$lastSentDoorButtonLightMode = yte$doorButtonLightMode;
            yte$lastSentFloorCancelMode = yte$floorCancelMode;
            yte$lastSentArrivalLanternTriggerMode = yte$arrivalLanternTriggerMode;
            yte$lastSentServiceMode = yte$serviceMode;
            yte$liftNumber = liftNumber;
            yte$lastSentLiftNumber = liftNumber;

            final long liftId = lift.getId();
            final YteLiftConfig config = new YteLiftConfig(liftId, upSpeed, downSpeed, upAccel, downAccel,
                    yte$directionParametersLinked, adoDistance, levellingDistance, levellingSpeed, yte$motionProfile,
                    yte$doorHoldEnabled, yte$doorButtonLightMode, yte$floorCancelMode, false,
                    yte$arrivalLanternTriggerMode, yte$serviceMode, liftNumber);
            config.setDoorOpenDelaySeconds(doorOpenDelaySeconds);
            config.setArrowMode(yte$arrowMode);
            YteLiftConfigStore.put(config);

            final YteUpdateDataRequest request = new YteUpdateDataRequest(
                    config, YteMinecraftClientData.getInstance());
            InitClient.REGISTRY_CLIENT.sendPacketToServer(
                    new YtePacketUpdateData(request));
        }
    }

    @Unique
    private void yte$positionMinusPlus(ButtonWidgetExtension minus, ButtonWidgetExtension plus, int row) {
        final int y = yte$contentY(row);
        minus.setX2(0);
        minus.setY2(y);
        minus.setWidth2(IGui.SQUARE_SIZE);
        plus.setX2(IGui.PANEL_WIDTH - IGui.SQUARE_SIZE);
        plus.setY2(y);
        plus.setWidth2(IGui.SQUARE_SIZE);
    }

    @Unique
    private void yte$positionFullWidth(ButtonWidgetExtension button, int row) {
        button.setX2(0);
        button.setY2(yte$contentY(row));
        button.setWidth2(IGui.PANEL_WIDTH);
    }

    @Unique
    private void yte$positionFullWidth(CheckboxWidgetExtension checkbox, int row) {
        checkbox.setX2(0);
        checkbox.setY2(yte$contentY(row));
        checkbox.setWidth2(IGui.PANEL_WIDTH);
    }

    @Unique
    private static TextFieldWidgetExtension yte$createNumberField(double value) {
        final TextFieldWidgetExtension field = new TextFieldWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE, 12, TextCase.DEFAULT, null, "0");
        field.setWidth2(IGui.PANEL_WIDTH - IGui.TEXT_FIELD_PADDING);
        field.setText2(Double.toString(value));
        return field;
    }

    @Unique
    private static TextFieldWidgetExtension yte$createLiftNumberField() {
        final TextFieldWidgetExtension field = new TextFieldWidgetExtension(0, 0, 0, IGui.SQUARE_SIZE, 4, TextCase.DEFAULT, null, "");
        field.setWidth2(IGui.PANEL_WIDTH - IGui.TEXT_FIELD_PADDING);
        return field;
    }

    @Unique
    private void yte$positionField(TextFieldWidgetExtension field, int row) {
        field.setX2(IGui.TEXT_FIELD_PADDING / 2);
        field.setY2(yte$contentY(row));
        field.setWidth2(IGui.PANEL_WIDTH - IGui.TEXT_FIELD_PADDING);
    }

    @Unique
    private void yte$positionSlider(WidgetShorterSlider slider, int row) {
        slider.setX2(0);
        slider.setY2(yte$contentY(row));
        slider.setHeight(IGui.SQUARE_SIZE);
        slider.setWidth2(IGui.PANEL_WIDTH);
    }

    @Unique
    private void yte$toggleDirectionParametersLinked() {
        final double upSpeed = yte$professionalMode
                ? yte$parseNumber(yte$speedField, yte$lastSentSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED)
                : yte$getEasyModeValue(0, yte$sliderSpeed, valueToSpeed(yte$sliderSpeed.getIntValue()));
        final double upAcceleration = yte$professionalMode
                ? yte$parseNumber(yte$accelerationField, yte$lastSentAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION)
                : yte$getEasyModeValue(2, yte$sliderAcceleration, valueToAccel(yte$sliderAcceleration.getIntValue()));

        yte$downSpeedField.setText2(Double.toString(upSpeed));
        yte$downAccelerationField.setText2(Double.toString(upAcceleration));
        yte$easyModeValues[1] = upSpeed;
        yte$easyModeValues[3] = upAcceleration;
        yte$sliderDownSpeed.setValue(speedToValue(upSpeed));
        yte$sliderDownAcceleration.setValue(accelToValue(upAcceleration));
        yte$easyModeSliderAnchors[1] = yte$sliderDownSpeed.getIntValue();
        yte$easyModeSliderAnchors[3] = yte$sliderDownAcceleration.getIntValue();
        yte$easyModeSliderTouched[1] = false;
        yte$easyModeSliderTouched[3] = false;

        yte$directionParametersLinked = !yte$directionParametersLinked;
        yte$layoutContent();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$toggleMotionProfile() {
        yte$motionProfile = yte$motionProfile.next();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$cycleArrowMode() {
        yte$arrowMode = yte$arrowMode.next();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$toggleDoorHold() {
        yte$doorHoldEnabled = !yte$doorHoldEnabled;
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$toggleDoorButtonLightMode() {
        yte$doorButtonLightMode = yte$doorButtonLightMode.nextSelectable();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$toggleFloorCancelMode() {
        yte$floorCancelMode = yte$floorCancelMode.next();
        yte$updateModeWidgets();
    }

    /* 到站灯触发配置按钮已隐藏。
    @Unique
    private void yte$toggleArrivalLanternTriggerMode() {
        yte$arrivalLanternTriggerMode = yte$arrivalLanternTriggerMode.next();
        yte$updateModeWidgets();
    }
    */

    @Unique
    private void yte$toggleServiceMode() {
        yte$serviceMode = yte$serviceMode.next();
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$toggleProfessionalMode() {
        final double[] values = yte$computeCurrentValues();
        final double doorOpenDelaySeconds = yte$getDoorOpenDelaySeconds(values[4] == 0);
        yte$syncValuesToServer(values, doorOpenDelaySeconds);
        if (yte$professionalMode) {
            yte$setEasyModeValues(
                    yte$parseNumber(yte$speedField, yte$lastSentSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED),
                    yte$directionParametersLinked ? yte$parseNumber(yte$speedField, yte$lastSentSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED)
                            : yte$parseNumber(yte$downSpeedField, yte$lastSentDownSpeed, YteLiftConfig.MIN_SPEED, YteLiftConfig.MAX_SPEED),
                    yte$parseNumber(yte$accelerationField, yte$lastSentAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION),
                    yte$directionParametersLinked ? yte$parseNumber(yte$accelerationField, yte$lastSentAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION)
                            : yte$parseNumber(yte$downAccelerationField, yte$lastSentDownAccel, YteLiftConfig.MIN_ACCELERATION, YteLiftConfig.MAX_ACCELERATION),
                    yte$parseNumber(yte$adoDistanceField, yte$lastSentAdoDistance, YteLiftConfig.MAX_ADO_DISTANCE),
                    yte$parseNumber(yte$levellingDistanceField, yte$lastSentLevellingDistance, YteLiftConfig.MAX_LEVELLING_DISTANCE),
                    yte$parseNumber(yte$levellingSpeedField, yte$lastSentLevellingSpeed, YteLiftConfig.MAX_LEVELLING_SPEED));
        } else {
            yte$syncFieldsFromValues(
                    yte$getEasyModeValue(0, yte$sliderSpeed, valueToSpeed(yte$sliderSpeed.getIntValue())),
                    yte$directionParametersLinked ? yte$getEasyModeValue(0, yte$sliderSpeed, valueToSpeed(yte$sliderSpeed.getIntValue()))
                            : yte$getEasyModeValue(1, yte$sliderDownSpeed, valueToSpeed(yte$sliderDownSpeed.getIntValue())),
                    yte$getEasyModeValue(2, yte$sliderAcceleration, valueToAccel(yte$sliderAcceleration.getIntValue())),
                    yte$directionParametersLinked ? yte$getEasyModeValue(2, yte$sliderAcceleration, valueToAccel(yte$sliderAcceleration.getIntValue()))
                            : yte$getEasyModeValue(3, yte$sliderDownAcceleration, valueToAccel(yte$sliderDownAcceleration.getIntValue())),
                    yte$getEasyModeValue(4, yte$sliderAdoDistance, valueToAdoDistance(yte$sliderAdoDistance.getIntValue())),
                    yte$getEasyModeValue(5, yte$sliderLevellingDistance, valueToLevellingDistance(yte$sliderLevellingDistance.getIntValue())),
                    yte$getEasyModeValue(6, yte$sliderLevellingSpeed, valueToLevellingSpeed(yte$sliderLevellingSpeed.getIntValue())));
        }
        yte$setDoorOpenDelaySlider(doorOpenDelaySeconds);
        yte$doorOpenDelayField.setText2(Double.toString(doorOpenDelaySeconds));
        yte$professionalMode = !yte$professionalMode;
        yte$updateModeWidgets();
    }

    @Unique
    private void yte$setEasyModeValues(double upSpeed, double downSpeed, double upAcceleration, double downAcceleration, double adoDistance,
            double levellingDistance, double levellingSpeed) {
        yte$easyModeValues[0] = upSpeed;
        yte$easyModeValues[1] = downSpeed;
        yte$easyModeValues[2] = upAcceleration;
        yte$easyModeValues[3] = downAcceleration;
        yte$easyModeValues[4] = adoDistance;
        yte$easyModeValues[5] = levellingDistance;
        yte$easyModeValues[6] = levellingSpeed;

        yte$sliderSpeed.setValue(speedToValue(upSpeed));
        yte$sliderDownSpeed.setValue(speedToValue(downSpeed));
        yte$sliderAcceleration.setValue(accelToValue(upAcceleration));
        yte$sliderDownAcceleration.setValue(accelToValue(downAcceleration));
        yte$sliderAdoDistance.setValue(adoDistanceToValue(adoDistance));
        yte$sliderLevellingDistance.setValue(levellingDistanceToValue(levellingDistance));
        yte$sliderLevellingSpeed.setValue(levellingSpeedToValue(levellingSpeed));

        yte$easyModeSliderAnchors[0] = yte$sliderSpeed.getIntValue();
        yte$easyModeSliderAnchors[1] = yte$sliderDownSpeed.getIntValue();
        yte$easyModeSliderAnchors[2] = yte$sliderAcceleration.getIntValue();
        yte$easyModeSliderAnchors[3] = yte$sliderDownAcceleration.getIntValue();
        yte$easyModeSliderAnchors[4] = yte$sliderAdoDistance.getIntValue();
        yte$easyModeSliderAnchors[5] = yte$sliderLevellingDistance.getIntValue();
        yte$easyModeSliderAnchors[6] = yte$sliderLevellingSpeed.getIntValue();
        for (int i = 0; i < yte$easyModeSliderTouched.length; i++) {
            yte$easyModeSliderTouched[i] = false;
        }
    }

    @Unique
    private double yte$getEasyModeValue(int index, WidgetShorterSlider slider, double sliderValue) {
        if (slider.getIntValue() != yte$easyModeSliderAnchors[index]) {
            yte$easyModeSliderTouched[index] = true;
        }
        return yte$easyModeSliderTouched[index] ? sliderValue : yte$easyModeValues[index];
    }

    @Unique
    private void yte$syncFieldsFromValues(double upSpeed, double downSpeed, double upAcceleration, double downAcceleration, double adoDistance,
            double levellingDistance, double levellingSpeed) {
        yte$speedField.setText2(Double.toString(upSpeed));
        yte$downSpeedField.setText2(Double.toString(downSpeed));
        yte$accelerationField.setText2(Double.toString(upAcceleration));
        yte$downAccelerationField.setText2(Double.toString(downAcceleration));
        yte$adoDistanceField.setText2(Double.toString(adoDistance));
        yte$levellingDistanceField.setText2(Double.toString(levellingDistance));
        yte$levellingSpeedField.setText2(Double.toString(levellingSpeed));
    }

    @Unique
    private void yte$updateModeWidgets() {
        final boolean sizeTab = yte$activeTab == TAB_BASE;
        final boolean motionTab = yte$activeTab == TAB_MOTION;
        final boolean levelTab = yte$activeTab == TAB_LEVEL;
        final boolean doorTab = yte$activeTab == TAB_DOOR;

        // 原版控件：尺寸与外观标签（按行可视区显隐，避免越界穿透顶部标签栏或劫持点击）
        final boolean row4 = sizeTab && yte$isRowVisible(4);
        final boolean row5 = sizeTab && yte$isRowVisible(5);
        final boolean row6 = sizeTab && yte$isRowVisible(6);
        final boolean row7 = sizeTab && yte$isRowVisible(7);
        final boolean row8 = sizeTab && yte$isRowVisible(8);
        final boolean row9 = sizeTab && yte$isRowVisible(9);
        buttonHeightMinus.setVisibleMapped(row4);
        buttonHeightAdd.setVisibleMapped(row4);
        buttonWidthMinus.setVisibleMapped(row5);
        buttonWidthAdd.setVisibleMapped(row5);
        buttonDepthMinus.setVisibleMapped(row6);
        buttonDepthAdd.setVisibleMapped(row6);
        buttonOffsetXMinus.setVisibleMapped(row7);
        buttonOffsetXAdd.setVisibleMapped(row7);
        buttonOffsetYMinus.setVisibleMapped(row8);
        buttonOffsetYAdd.setVisibleMapped(row8);
        buttonOffsetZMinus.setVisibleMapped(row9);
        buttonOffsetZAdd.setVisibleMapped(row9);
        buttonIsDoubleSided.setVisibleMapped(sizeTab && yte$isRowVisible(11));
        buttonLiftStyle.setVisibleMapped(sizeTab && yte$isRowVisible(12));
        buttonRotateAnticlockwise.setVisibleMapped(sizeTab && yte$isRowVisible(13));
        buttonRotateClockwise.setVisibleMapped(sizeTab && yte$isRowVisible(14));
        yte$liftNumberField.setVisibleMapped(sizeTab && yte$isRowVisible(2));

        // 专业模式为全局 footer（运行/平层标签下显示），其余模式开关仅属于运行标签
        yte$professionalModeButton.setVisibleMapped(motionTab || levelTab);
        yte$directionLinkButton.setVisibleMapped(motionTab && yte$isRowVisible(1));
        yte$motionProfileButton.setVisibleMapped(motionTab && yte$isRowVisible(2));
        yte$arrowModeButton.setVisibleMapped(motionTab && yte$isRowVisible(3));
        yte$arrowModeButton.active = yte$serviceMode.canCustomizeArrowMode();

        // 门与楼层标签
        yte$doorHoldButton.setVisibleMapped(doorTab && yte$isRowVisible(1));
        yte$doorButtonLightModeButton.setVisibleMapped(doorTab && yte$isRowVisible(2));
        yte$floorCancelModeButton.setVisibleMapped(doorTab && yte$isRowVisible(3));
        /* 到站灯触发配置按钮已隐藏。
        yte$arrivalLanternTriggerModeButton.setVisibleMapped(doorTab && yte$isRowVisible(4));
        */
        yte$serviceModeButton.setVisibleMapped(doorTab && yte$isRowVisible(4));

        // 运行参数：滑块/文本框
        final boolean motionRow5 = motionTab && yte$isRowVisible(5);
        final boolean motionRow7 = motionTab && yte$isRowVisible(7);
        final boolean motionRow9 = motionTab && !yte$directionParametersLinked && yte$isRowVisible(9);
        final boolean motionRow11 = motionTab && !yte$directionParametersLinked && yte$isRowVisible(11);
        yte$sliderSpeed.setVisibleMapped(motionRow5 && !yte$professionalMode);
        yte$speedField.setVisibleMapped(motionRow5 && yte$professionalMode);
        yte$sliderAcceleration.setVisibleMapped(motionRow7 && !yte$professionalMode);
        yte$accelerationField.setVisibleMapped(motionRow7 && yte$professionalMode);
        yte$sliderDownSpeed.setVisibleMapped(motionRow9 && !yte$professionalMode);
        yte$downSpeedField.setVisibleMapped(motionRow9 && yte$professionalMode);
        yte$sliderDownAcceleration.setVisibleMapped(motionRow11 && !yte$professionalMode);
        yte$downAccelerationField.setVisibleMapped(motionRow11 && yte$professionalMode);

        // 平层参数：滑块/文本框
        final boolean levelRow2 = levelTab && yte$isRowVisible(2);
        final boolean levelRow4 = levelTab && yte$isRowVisible(4);
        final boolean levelRow6 = levelTab && yte$isRowVisible(6);
        final boolean levelRow8 = levelTab && yte$isRowVisible(8);
        yte$sliderAdoDistance.setVisibleMapped(levelRow2 && !yte$professionalMode);
        yte$adoDistanceField.setVisibleMapped(levelRow2 && yte$professionalMode);
        yte$sliderDoorOpenDelay.setVisibleMapped(levelRow4 && !yte$professionalMode);
        yte$doorOpenDelayField.setVisibleMapped(levelRow4 && yte$professionalMode);
        yte$sliderLevellingDistance.setVisibleMapped(levelRow6 && !yte$professionalMode);
        yte$levellingDistanceField.setVisibleMapped(levelRow6 && yte$professionalMode);
        yte$sliderLevellingSpeed.setVisibleMapped(levelRow8 && !yte$professionalMode);
        yte$levellingSpeedField.setVisibleMapped(levelRow8 && yte$professionalMode);

        // 按钮文本状态
        yte$professionalModeButton.setMessage2(new Text(TextHelper.translatable(yte$professionalMode
                ? "gui.yte.lift_professional_mode_on"
                : "gui.yte.lift_professional_mode_off").data));
        yte$directionLinkButton.setMessage2(new Text(TextHelper.translatable(yte$directionParametersLinked
                ? "gui.yte.lift_direction_link_on"
                : "gui.yte.lift_direction_link_off").data));
        yte$motionProfileButton.setMessage2(new Text(TextHelper.translatable(
                yte$motionProfile.getTranslationKey()).data));
        yte$arrowModeButton.setMessage2(new Text(TextHelper.translatable(
                yte$serviceMode.getEffectiveArrowMode(yte$arrowMode).getTranslationKey()).data));
        yte$doorHoldButton.setMessage2(new Text(TextHelper.translatable(yte$doorHoldEnabled
                ? "gui.yte.lift_door_hold_on"
                : "gui.yte.lift_door_hold_off").data));
        yte$doorButtonLightModeButton.setMessage2(new Text(TextHelper.translatable(
                yte$doorButtonLightMode.getTranslationKey()).data));
        yte$floorCancelModeButton.setMessage2(new Text(TextHelper.translatable(
                yte$floorCancelMode.getTranslationKey()).data));
        /* 到站灯触发配置按钮已隐藏。
        yte$arrivalLanternTriggerModeButton.setMessage2(new Text(TextHelper.translatable(
                yte$arrivalLanternTriggerMode.getTranslationKey()).data));
        */
        yte$serviceModeButton.setMessage2(new Text(TextHelper.translatable(
                yte$serviceMode.getTranslationKey()).data));
    }

    @Unique
    private void yte$drawModeLabel(GraphicsHolder graphicsHolder, String inputKey, String valueKey, double value, int row) {
        if (!yte$isRowVisible(row)) {
            return;
        }
        graphicsHolder.drawText(TextHelper.translatable(yte$professionalMode ? inputKey : valueKey,
                        String.format(Locale.ROOT, "%.2f", value)), 0,
                yte$contentY(row) + IGui.TEXT_PADDING,
                IGui.ARGB_WHITE, false, GraphicsHolder.getDefaultLight());
    }

    @Unique
    private static double yte$parseNumber(TextFieldWidgetExtension field, double fallback, double maximum) {
        return yte$parseNumber(field, fallback, 0, maximum);
    }

    @Unique
    private static double yte$parseNumber(TextFieldWidgetExtension field, double fallback, double minimum, double maximum) {
        try {
            final double value = Double.parseDouble(field.getText2().trim().replace(',', '.'));
            return Double.isFinite(value) ? Math.max(minimum, Math.min(maximum, value)) : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Unique
    private static double valueToSpeed(int sliderValue) {
        return sliderValue == 0 ? 0.1 : sliderValue * 0.5;
    }

    @Unique
    private static int speedToValue(double speed) {
        return yte$floorToSlider(speed, 0.5, SPEED_SLIDER_MAX);
    }

    @Unique
    private static double valueToAccel(int sliderValue) {
        return sliderValue == 0 ? 0.1 : sliderValue * 0.5;
    }

    @Unique
    private static int accelToValue(double accel) {
        return yte$floorToSlider(accel, 0.5, ACCEL_SLIDER_MAX);
    }

    @Unique
    private static double valueToAdoDistance(int sliderValue) {
        return sliderValue / 100.0;
    }

    @Unique
    private static int adoDistanceToValue(double distance) {
        return yte$floorToSlider(distance, 0.01, ADO_DISTANCE_SLIDER_MAX);
    }

    @Unique
    private static double valueToLevellingDistance(int sliderValue) {
        return sliderValue / 20.0;
    }

    @Unique
    private static int levellingDistanceToValue(double distance) {
        return yte$floorToSlider(distance, 0.05, LEVELLING_DISTANCE_SLIDER_MAX);
    }

    @Unique
    private static double valueToLevellingSpeed(int sliderValue) {
        return sliderValue / 20.0;
    }

    @Unique
    private static int levellingSpeedToValue(double speed) {
        return yte$floorToSlider(speed, 0.05, LEVELLING_SPEED_SLIDER_MAX);
    }

    @Unique
    private static int yte$floorToSlider(double value, double step, int maximum) {
        return Math.max(0, Math.min(maximum, (int) Math.floor(value / step + 1E-9)));
    }
}
