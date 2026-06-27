package com.rt.deepal.car;

import android.util.Log;

import mega.car.MegaCarProperty;

/**
 * Чтение состояний автомобиля Deepal через MegaCarProperty.
 *
 * ТЕСТОВЫЙ НАБОР: климат + обогрев сидений + вентиляция сидений.
 * Формат строки: "index=value,index=value,..." (как в xanavi).
 *
 * Индексы:
 *   0  AC вкл/выкл
 *   1  температура водителя (float)
 *   2  температура пассажира (float)
 *   3  уровень вентилятора (обдув)
 *   4  макс. охлаждение
 *   5  обогрев сиденья ПЛ
 *   6  обогрев сиденья ПП
 *   7  обогрев сиденья ЗЛ
 *   8  обогрев сиденья ЗП
 *   9  вентиляция сиденья ПЛ
 *   10 вентиляция сиденья ПП
 *   11 вентиляция сиденья ЗЛ
 *   12 вентиляция сиденья ЗП
 *   13 обогрев руля
 *   14 обогрев заднего стекла
 *   15 обогрев переднего стекла
 *
 * Геттеры SDK: getIntProp(id), getFloatProp(id).
 */
public class VehicleStateReader {
    private static final String TAG = "VehicleStateReader";

    // --- Климат ---
    private static final int ID_AIR_CD_AC_MODE          = 33554438;  // AC вкл/выкл
    private static final int ID_TEMPERATURE_FRONTLEFT   = 33554551;  // temp водителя (=0x2000077)
    private static final int ID_TEMPERATURE_FRONTRIGHT  = 33554552;  // temp пассажира (=0x2000078)
    private static final int ID_BLW_LEVEL_FRONT         = 33554558;  // уровень вентилятора (=0x200007e)
    private static final int ID_AIR_CD_AC_MAX_MODE      = 33554439;  // макс. охлаждение

    // --- Обогрев сидений (уровень 0..3) ---
    private static final int ID_SEAT_HEAT_FRONTLEFT     = 33554568;
    private static final int ID_SEAT_HEAT_FRONTRIGHT    = 33554569;
    private static final int ID_SEAT_HEAT_REARLEFT      = 33554570;
    private static final int ID_SEAT_HEAT_REARRIGHT     = 33554572;

    // --- Вентиляция сидений (уровень 0..3) ---
    private static final int ID_SEAT_VENT_FRONTLEFT     = 33554573;
    private static final int ID_SEAT_VENT_FRONTRIGHT    = 33554574;
    private static final int ID_SEAT_VENT_REARLEFT      = 33554575;
    private static final int ID_SEAT_VENT_REARRIGHT     = 33554577;

    // --- Руль / стекло (обогрев) ---
    private static final int ID_STEERING_WHEEL_HEATING  = 50331649;  // обогрев руля
    private static final int ID_REAR_DEFROST            = 33554459;  // обогрев заднего стекла (=0x200001b)
    private static final int ID_FRONT_DEFROST           = 33554486;  // обогрев переднего стекла

    /**
     * @return строка состояния "0=val,...,12=val" или "" если SDK недоступен.
     */
    public static String read() {
        MegaCarProperty cp = CommandExecutor.getInstance().getCarProperty();
        if (cp == null) {
            Log.w(TAG, "carProperty null — состояние недоступно");
            return "";
        }

        StringBuilder sb = new StringBuilder();
        // Климат
        appendState(sb, 0, readInt(cp, ID_AIR_CD_AC_MODE));
        appendState(sb, 1, readFloat(cp, ID_TEMPERATURE_FRONTLEFT));
        appendState(sb, 2, readFloat(cp, ID_TEMPERATURE_FRONTRIGHT));
        appendState(sb, 3, readInt(cp, ID_BLW_LEVEL_FRONT));
        appendState(sb, 4, readInt(cp, ID_AIR_CD_AC_MAX_MODE));
        // Обогрев сидений
        appendState(sb, 5, readInt(cp, ID_SEAT_HEAT_FRONTLEFT));
        appendState(sb, 6, readInt(cp, ID_SEAT_HEAT_FRONTRIGHT));
        appendState(sb, 7, readInt(cp, ID_SEAT_HEAT_REARLEFT));
        appendState(sb, 8, readInt(cp, ID_SEAT_HEAT_REARRIGHT));
        // Вентиляция сидений
        appendState(sb, 9, readInt(cp, ID_SEAT_VENT_FRONTLEFT));
        appendState(sb, 10, readInt(cp, ID_SEAT_VENT_FRONTRIGHT));
        appendState(sb, 11, readInt(cp, ID_SEAT_VENT_REARLEFT));
        appendState(sb, 12, readInt(cp, ID_SEAT_VENT_REARRIGHT));
        // Руль / стекло
        appendState(sb, 13, readInt(cp, ID_STEERING_WHEEL_HEATING));
        appendState(sb, 14, readInt(cp, ID_REAR_DEFROST));
        appendState(sb, 15, readInt(cp, ID_FRONT_DEFROST));

        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1); // убрать хвостовую запятую
        }
        String result = sb.toString();
        Log.d(TAG, "States: " + result);
        return result;
    }

    private static void appendState(StringBuilder sb, int index, Object value) {
        sb.append(index).append('=').append(value).append(',');
    }

    private static int readInt(MegaCarProperty cp, int id) {
        try {
            return cp.getIntProp(id);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static float readFloat(MegaCarProperty cp, int id) {
        try {
            return cp.getFloatProp(id);
        } catch (Throwable t) {
            return 0f;
        }
    }

    private VehicleStateReader() {
    }
}
