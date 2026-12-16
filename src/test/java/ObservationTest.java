import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * 課題 12-2 Observation クラス LocalDateTime・DateTimeFormatter 単体テスト
 * 
 * @version (20261202)
 */
public class ObservationTest {

    /**
     * フィールド waitHour の型および初期値（0）の検証
     */
    @Test
    public void testFieldSpec() {
        try {
            Field waitHourField = Observation.class.getDeclaredField("waitHour");
            assertEquals(int.class, waitHourField.getType(),
                "Observationクラスのフィールド waitHour の型は int にしてください!");

            Observation obs = new Observation();
            assertEquals(0, waitHourField.getInt(obs),
                "Observationクラスのフィールド waitHour の初期値は 0 にしてください!");
        } catch (NoSuchFieldException e) {
            fail("Observationクラスにフィールド waitHour が定義されていません!");
        } catch (IllegalAccessException e) {
            fail("Observationクラスのフィールド waitHour に外部クラスからアクセスできません（private になっていないか確認してください）!");
        }
    }

    /**
     * getReactionTime(LocalDateTime) の検証（待機0時間・31時間後の日付またぎ加算・書式フォーマット）
     */
    @Test
    public void testGetReactionTime() {
        try {
            Field waitHourField = Observation.class.getDeclaredField("waitHour");
            Method getReactionTime = Observation.class.getMethod("getReactionTime", LocalDateTime.class);
            assertEquals(String.class, getReactionTime.getReturnType(),
                "getReactionTime(LocalDateTime) の戻り値型は String にしてください!");

            Observation obs = new Observation();
            LocalDateTime baseTime = LocalDateTime.of(2026, 5, 10, 9, 5, 3);

            // 1. 初期状態（waitHour = 0）での書式確認（M/d H時m分ss秒）
            assertEquals("5/10 9時5分03秒", getReactionTime.invoke(obs, baseTime),
                "waitHour=0 のときの出力書式が \"M/d H時m分ss秒\" と一致しません（大文字・小文字を確認してください）!");

            // 2. 31時間後（翌日 5/11 16時5分03秒）の加算確認
            waitHourField.setInt(obs, 31);
            assertEquals("5/11 16時5分03秒", getReactionTime.invoke(obs, baseTime),
                "waitHour=31 を設定したときの31時間後の計算結果が不正です!");

            // 3. 月末またぎ（5/31 10時0分00秒 + 31時間 -> 6/1 17時0分00秒）
            LocalDateTime monthEnd = LocalDateTime.of(2026, 5, 31, 10, 0, 0);
            assertEquals("6/1 17時0分00秒", getReactionTime.invoke(obs, monthEnd),
                "月をまたぐ時間加算（5/31 + 31時間 -> 6/1）が正しく計算できていません!");
        } catch (NoSuchFieldException e) {
            fail("Observationクラスにフィールド waitHour が定義されていません!");
        } catch (NoSuchMethodException e) {
            fail("Observationクラスに public String getReactionTime(LocalDateTime now) が定義されていません!");
        } catch (IllegalAccessException e) {
            fail("Observationクラスのメンバにアクセスできません（public になっているか確認してください）!");
        } catch (InvocationTargetException e) {
            fail("getReactionTime() の実行中に例外が発生しました: " + e.getCause());
        }
    }
}