# 課題 12-2: 日付

### 課題の説明

バイオテクノロジー実習の資料に目を通していたところ、「試料の準備を終えてから反応が完了するまで31時間インキュベータ内に放置してから観察する」と書かれていた。しかし、暗算でその時刻を計算して間違うと再実験になってしまう。

そこで、以下の2つのメンバを持つ `Observation` クラスを定義し、教科書の「練習問題15-4」および「実行結果の例」を参考にして、**引数 `now` で受け取った日時からフィールド `waitHour` 時間後の日時**を計算し、指定された書式の文字列として返す `getReactionTime` メソッドを作成しなさい。

### Observationクラスのメンバ
| フィールド名   | 型   | 初期値 | アクセス修飾子 |
|----------|-----|-----|-----------------|
| `waitHour` | `int` | `0`   | `public`  | 

| メソッド名 | 引数のリスト | 戻り値の型 | アクセス修飾子 | 処理内容 |
| :--- | :--- | :--- | :--- | :--- |
| `getReactionTime` | `Date now` | `String` | `public` | 引数 `now` の日時から `waitHour` 時間後の日時を求め、`"M/d HH時mm分ss秒"` の形式（例：`"7/3 18時22分05秒"`）の文字列にして返す。 |

> **【実装のルール・ヒント】**
> * メソッド内で新たに `new Date()` を生成せず、必ず**引数 `now` で受け取った日時**を基準に計算すること。
> * 経過時間は固定値（`31`）ではなく、必ず**フィールド `this.waitHour`** の値を使用すること。
> * 表示書式は **月・日は1〜2桁（ゼロ埋めなし）**、**時（24時間制）・分・秒は2桁（ゼロ埋めあり）** とし、日付と時刻の間には**半角スペース1つ**を入れること（`SimpleDateFormat` のパターンは `"M/d HH時mm分ss秒"`）。
> * 教科書の「練習問題15-4」と同様に `Calendar` と `SimpleDateFormat` を利用する方法のほか、`now.toInstant()` から `LocalDateTime` と `DateTimeFormatter` に変換して計算しても構いません。

---

### 提出・編集対象ファイル

| ファイル名 | 扱い | 内容 |
| :--- | :--- | :--- |
| `Observation.java` | **新規作成・提出対象** | 上記仕様に従って `Observation` クラスを作成する。 |
| `ProgC2.java` | **変更・提出不要** | 下記のコードをそのまま使用する。 |

---

### ProgC2.java (変更・提出不要)
```java
import java.util.Date;

public class ProgC2 {

    public static void main(String[] args) {
        Observation o = new Observation();
        o.waitHour = 31;
        Date now = new Date();
        System.out.println(o.getReactionTime(now));
    }

}
```

### 実行結果の例 （7月2日11時22分05秒 にプログラムを起動した場合）
```
7/3 18時22分05秒
```
