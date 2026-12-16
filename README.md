# 課題 12-2: 日時API（LocalDateTime による反応終了時刻の算出）

### 課題の説明

バイオテクノロジー実習の資料に目を通していたところ、「試料の準備を終えてから反応が完了するまで31時間インキュベータ内に放置してから観察する」と書かれていた。しかし、暗算でその時刻を計算して間違うと再実験になってしまう。

そこで、以下の2つのメンバを持つ `Observation` クラスを定義し、LMSの解説（`LocalDateTime` クラス・`ProgCPra15x`）を参考にして、**引数 `t1`（または `now`） で受け取った日時からフィールド `waitHour` 時間後の日時**を計算し、指定された書式の文字列として返す `getReactionTime` メソッドを作成しなさい。

`ProgC2.main()` を実行したとき、実行結果の例のようになるように `Observation.java` を作成しなさい。

### Observationクラスのメンバ
| フィールド名 | 型 | 初期値 | アクセス修飾子 | 説明 |
| :--- | :--- | :--- | :--- | :--- |
| `waitHour` | `int` | `0` | `public` | インキュベータ内で放置する時間（単位：時間） |

| メソッド名 | 引数のリスト | 戻り値 | アクセス修飾子 | 処理内容 |
| :--- | :--- | :--- | :--- | :--- |
| `getReactionTime` | `LocalDateTime t1` | `String` | `public` | 引数で受け取った日時から `waitHour` 時間後の日時を計算し、`"M/d H時m分ss秒"` の書式で整形した文字列を返す（例：`"12/17 17時03分00秒"`）。 |
> **【実装のヒント】**
> * ファイルの先頭に `import java.time.*;` と `import java.time.format.*;`（または `import java.time.LocalDateTime;` と `import java.time.format.DateTimeFormatter;`）を記述すること。
> * LMSの解説（`ProgCPra15x`）では日数の加算に `.plusDays(...)` を使っていますが、今回は**時間単位の加算**を行います。
> * 日時を指定の書式で文字列に変換するには、`DateTimeFormatter.ofPattern("M/d H時m分ss秒")` で書式オブジェクトを作成し、加算後の `LocalDateTime` に対して `.format(...)` を呼び出します。
> * パターン文字の `M`（月）・`d`（日）・`H`（24時間制の時）・`m`（分）は1桁のときゼロ埋めなし、`ss`（秒）は2桁ゼロ埋めになります。大文字・小文字を間違えないよう注意してください。
---

### 提出・編集対象ファイル

| ファイル名 | 扱い | 内容 |
| :--- | :--- | :--- |
| `Observation.java` | **新規作成・提出対象** | 上記仕様に従って `Observation` クラスを作成する。 |
| `ProgC2.java` | **変更・提出不要** | 下記のコードをそのまま使用する。 |

---

### ProgC2.java (変更・提出不要)
```java
import java.time.LocalDateTime;

public class ProgC2 {
    public static void main(String[] args) {
        Observation obs = new Observation();
        obs.waitHour = 31;
        LocalDateTime now = LocalDateTime.now();
        System.out.println(obs.getReactionTime(now));
    }
}
```

### 実行結果の例（2026年12月16日 10時03分00秒 に実行した場合）
```
12/17 17時03分00秒
```

※ LocalDateTime.now() で現在時刻を取得しているため、実際の出力はプログラムを実行した日時から31時間後の時刻になります。