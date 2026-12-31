# 云竹交通扩展Mod

**[简体中文](./README_zh-cn.md)** | [English](./README.md)

**云竹交通扩展Mod**是 [Minecraft Transit Railway Mod](https://github.com/jonafanho/Minecraft-Transit-Railway)
的装饰性附加模组，提供精美的**电梯**与**地铁站**元素，以美化您的轨交建造。

<img src="http://image.yunzhu.host/i/2026/08/24/6a8b1eb91396d.webp" style="width: 200px; height: auto;" />


---

## 功能特色

- 电梯装饰组件 (更多外呼、电梯门，到站灯，智能分配)
- 地铁站美化内容

---

## 安装说明

1. **克隆此仓库**
   ```bash
   git clone https://github.com/X-Funny/Yunzhu-Transit-Extension.git
   ```

2. **在您使用的 IDE 中同步 Gradle 项目**（如 IntelliJ IDEA）

3. **初次运行或切换 Minecraft 版本时：**
    - 同步 Gradle 项目
    - 在根项目中运行 `setupLibrary` Gradle 任务：
      ```bash
      ./gradlew setupLibrary
      ```  
    - 再次同步 Gradle 项目
---

## 许可协议

本项目的源代码与原创资源采用 [MIT 协议](https://raw.githubusercontent.com/X-Funny/Yunzhu-Transit-Extension/main/LICENSE) 开源。

> **注意：** MIT 协议**不覆盖**打包在 `assets/yte/font/` 下的第三方字体。所有第三方字体均各自遵循其原有许可协议，具体见下方 [字体许可](#字体许可) 表及 `assets/yte/font/` 中附带的对应许可文本文件。

---

## 字体许可

下表列出本模组 `assets/yte/font/` 资源目录中包含的第三方及特殊声明字体（未打包进资源目录的系统字体不在此列出；其余由本模组原创制作的字体随本项目 MIT 协议发布）。

| 字体名称                                                 | 资源文件                                                                              | 许可协议                                                                    |
|------------------------------------------------------|-----------------------------------------------------------------------------------|-------------------------------------------------------------------------|
| ACME LED v2                                          | `acme-led.ttf`, `hitachi_b85_2.ttf`, `hitachi_b85_2_1_left.ttf`                   | No copyright                                                            |
| CES 14x7 Regular                                     | `ces-14x7.ttf`                                                                    | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| DSEG7 Classic Bold Italic                            | `hitachi_b85.ttf`, `hitachi_b85_1_left.ttf` (`LICENSE.OFL-1.1`)                   | SIL Open Font License 1.1                                               |
| DSEG14 Classic Light Italic                          | `series1.otf`, `series1_x11.otf` (`LICENSE.OFL-1.1`)                              | SIL Open Font License 1.1                                               |
| Fujitec Computer Control Regular                     | `fujitec_computer_control.ttf`                                                    | FontStruct Non-Commercial License                                       |
| Hitachi Modern                                       | `hitachi_modern.ttf`                                                              | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| KONE M-Series Regular                                | `kone-m-series.ttf`                                                               | FontStruct Non-Commercial License                                       |
| Lehy3-727Arrow                                       | `shanghai_mitsubishi_727arrow.ttf`                                                | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Mitsubishi Dot Matrix Small (Generic) Regular        | `mitsubishi-dot-matrix-small-generic.ttf`                                         | FontStruct Non-Commercial License                                       |
| Mitsubishi Dot Matrix Small (Shanghai Tower) Regular | `mitsubishi-dot-matrix-small-shanghai-tower.ttf`                                  | FontStruct Non-Commercial License                                       |
| Mitsubishi Modern V3                                 | `mitsubishi_modern_v3.ttf`, `mitsubishi_modern_v3_1.ttf`, `mitsubishi_modern_v3_10.ttf` | Creative Commons Attribution License 3.0 (CC BY 3.0)              |
| Nimbus Sans L Bold                                   | `nimbus_sans_bold.ttf` (`LICENSE.NimbusSansL`)                                    | GNU General Public License Version 2+                                   |
| Old Mitsubishi Segment II                            | `mitsubishi_old_segmented_1.ttf`                                                  | Copyright (c) 2021, HJ2127                              |
| OTIS Series 3                                        | `otis_series_3.ttf`                                                               | No copyright                                                            |
| Ryoden LED Regular                                   | `ryoden-led.ttf`                                                                  | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Ryoden LED Small                                     | `ryoden-led-small.ttf`                                                            | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Schindler Led Regular                                | `schindler-led.ttf`                                                               | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Schindler Linea Regular                              | `schindler-linea.ttf`                                                             | Creative Commons Attribution-ShareAlike License 3.0 (CC BY-SA 3.0)      |
| Schindler Linea Large Regular                        | `schindler-linea-large.ttf`                                                       | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Schindler M-Line LED                                 | `schindler-m-line-led.ttf`                                                        | Creative Commons Attribution-ShareAlike License 3.0 (CC BY-SA 3.0)      |
| Schindler M-Series Segment                           | `schindler_m_series_segment.ttf`                                                  | Copyright (c) 2021, HJ2127_ATR1                        |
| Schindler R-Series LED Regular                       | `schindler_r_series_led.otf`                                                      | FontStruct Non-Commercial License                                       |
| SMEC EMIDS V1.4                                      | `shanghai_mitsubishi_lcd_1.ttf`                                                   | Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)|
| Thyssenkrupp Round Dot/2                             | `thyssenkrupp-round-dot-matrix.ttf`                                               | FontStruct Non-Commercial License                                       |
| Thyssenkrupp Square Dot/2                            | `thyssenkrupp-square-dot-matrix.ttf`                                              | FontStruct Non-Commercial License                                       |
| Tonic LED Regular                                    | `tonic-led.ttf`                                                                   | Creative Commons Attribution License 3.0 (CC BY 3.0)                    |
| Tonic Thin Regular                                   | `tonic-thin.ttf`                                                                  | Creative Commons Attribution-NonCommercial-ShareAlike 3.0 (CC BY-NC-SA 3.0) |
| Toshiba Segmented                                    | `toshiba-segmented.ttf`, `toshiba-segmented-1.ttf`                                | No copyright                                                            |
| WenQuanYi Micro Hei                                  | `wqy-microhei.ttc` (`LICENSE.Apache-2.0`)                                         | Apache License 2.0                                                      |
