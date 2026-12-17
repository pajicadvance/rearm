package me.pajic.rearm.config;

import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber;

import java.text.DecimalFormat;

public class ConfigUtil {

    public static ValidatedFloat steppedFloat(float defaultValue, float max, float min, float step, String format) {
        return ValidatedNumber.setFormat(
                ValidatedNumber.withIncrement(new ValidatedFloat(defaultValue, max, min, ValidatedNumber.WidgetType.TEXTBOX_WITH_BUTTONS), step),
                new DecimalFormat(format)
        );
    }

    public static ValidatedDouble steppedDouble(double defaultValue, double max, double min, double step, String format) {
        return ValidatedNumber.setFormat(
                ValidatedNumber.withIncrement(new ValidatedDouble(defaultValue, max, min, ValidatedNumber.WidgetType.TEXTBOX_WITH_BUTTONS), step),
                new DecimalFormat(format)
        );
    }
}
