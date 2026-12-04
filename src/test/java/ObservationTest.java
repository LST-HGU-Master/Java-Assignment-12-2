import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * 課題 12-2 (改訂版) Observation クラス 日時計算・書式整形単体テスト
 * 
 * @version (20220613)
 * @version (20261202) allow package-private waitHour, JST timezone lock, and immutability check
 */
public class ObservationTest {

    private static final TimeZone JST = TimeZone.getTimeZone("Asia/Tokyo");

    @BeforeAll
    static void setUpTimeZone() {
        TimeZone.setDefault(JST);
    }

    private static Date createJstDate(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(JST);
        cal.clear();
        cal.set(year, month - 1, day, hour, minute, second);
        return cal.getTime();
    }

    /**
     * フィールド waitHour の型・アクセス可能性（パッケージプライベートまたはpublic）・初期値(0)・代入動作の検証
     */
    @Test
    public void testWaitHour() {
        try {
            Field waitHour = Observation.class.getDeclaredField("waitHour");
            assertEquals(int.class, waitHour.getType(),
                "Observationクラスのフィールド waitHour の型は int にしてください!");

            Observation o = new Observation();
            assertEquals(0, waitHour.getInt(o),
                "Observationクラスのフィールド waitHour の初期値が 0 ではありません!");

            waitHour.setInt(o, 95);
            assertEquals(95, waitHour.getInt(o),
                "Observationクラスのフィールド waitHour への代入処理が不正です!");
        } catch (NoSuchFieldException e) {
            fail("Observationクラスにフィールド waitHour が定義されていません!");
        } catch (IllegalAccessException e) {
            fail("Observationクラスのフィールド waitHour に外部クラスからアクセスできません（private になっていないか確認してください）!");
        }
    }

    /**
     * getReactionTime(Date) の日時加算計算（31時間後・100時間後・年跨ぎ・now不変性）の検証
     */
    @Test
    public void testGetReactionTime() {
        try {
            Field waitHour = Observation.class.getDeclaredField("waitHour");
            Method getReactionTime = Observation.class.getMethod("getReactionTime", Date.class);
            assertEquals(String.class, getReactionTime.getReturnType(),
                "getReactionTime(Date) の戻り値型は String にしてください!");

            Observation o = new Observation();

            // 1. 実行例と同じケース: 2021/7/2 11:22:05 + 31時間 -> 7/3 18時22分05秒
            waitHour.setInt(o, 31);
            Date now1 = createJstDate(2021, 7, 2, 11, 22, 5);
            long beforeTime = now1.getTime();
            assertEquals("7/3 18時22分05秒", getReactionTime.invoke(o, now1),
                "31時間後の反応完了時刻表示が不正です!（引数 now とフィールド waitHour を使って計算しているか確認してください）");
            assertEquals(beforeTime, now1.getTime(),
                "getReactionTime() の中で引数 now の時刻自体を変更しないでください!");

            // 2. waitHour を変更したケース: 2021/7/2 11:22:05 + 100時間 -> 7/6 15時22分05秒
            waitHour.setInt(o, 100);
            Date now2 = createJstDate(2021, 7, 2, 11, 22, 5);
            assertEquals("7/6 15時22分05秒", getReactionTime.invoke(o, now2),
                "waitHour を 100 に変更したときの反応完了時刻表示が不正です!（31時間を固定値で書いていないか確認してください）");

            // 3. 年跨ぎのケース: 2026/12/31 20:00:00 + 10時間 -> 1/1 06時00分00秒
            waitHour.setInt(o, 10);
            Date nowYearEnd = createJstDate(2026, 12, 31, 20, 0, 0);
            assertEquals("1/1 06時00分00秒", getReactionTime.invoke(o, nowYearEnd),
                "年跨ぎ（12/31 20:00 + 10時間 -> 1/1 06時00分00秒）の日時計算が不正です!");
        } catch (NoSuchFieldException e) {
            fail("Observationクラスにフィールド waitHour が定義されていません!");
        } catch (NoSuchMethodException e) {
            fail("Observationクラスに public String getReactionTime(Date now) が定義されていません!");
        } catch (IllegalAccessException e) {
            fail("Observationクラスのメンバに外部からアクセスできません（private になっていないか確認してください）!");
        } catch (InvocationTargetException e) {
            fail("getReactionTime() の実行中に例外が発生しました: " + e.getCause());
        }
    }

    /**
     * 出力フォーマット（月・日のゼロ埋めなし、時・分・秒の2桁表示、24時間表記 HH）の検証
     */
    @Test
    public void testGetReactionTimeFormat() {
        try {
            Field waitHour = Observation.class.getDeclaredField("waitHour");
            Method getReactionTime = Observation.class.getMethod("getReactionTime", Date.class);

            Observation o = new Observation();
            waitHour.setInt(o, 0);

            // 1. 時・分・秒がすべて1桁になる時刻（2021/7/3 06:08:08）で2桁ゼロ埋め＆月日のゼロ埋めなしを検証
            Date morningTime = createJstDate(2021, 7, 3, 6, 8, 8);
            String outStr1 = (String) getReactionTime.invoke(o, morningTime);
            assertEquals("7/3 06時08分08秒", outStr1,
                "書式指定が不正です!（月・日はゼロ埋めなし、時・分・秒は2桁ゼロ埋めの \"M/d HH時mm分ss秒\" になっているか確認してください）");

            // 2. 午後の時刻（2021/7/2 16:55:25）で 24時間表記（HH）になっているかを検証
            Date afternoonTime = createJstDate(2021, 7, 2, 16, 55, 25);
            String outStr2 = (String) getReactionTime.invoke(o, afternoonTime);
            if ("7/2 04時55分25秒".equals(outStr2)) {
                fail("expected: <7/2 16時55分25秒> but was: <7/2 04時55分25秒> 時刻の書式文字が24時間表記(HH)ではなく12時間表記(hh)になっています!");
            }
            assertEquals("7/2 16時55分25秒", outStr2,
                "午後の時刻のフォーマット指定が不正です!");
        } catch (NoSuchFieldException e) {
            fail("Observationクラスにフィールド waitHour が定義されていません!");
        } catch (NoSuchMethodException e) {
            fail("Observationクラスに public String getReactionTime(Date now) が定義されていません!");
        } catch (IllegalAccessException e) {
            fail("Observationクラスのメンバに外部からアクセスできません（private になっていないか確認してください）!");
        } catch (InvocationTargetException e) {
            fail("getReactionTime() の実行中に例外が発生しました: " + e.getCause());
        }
    }
}