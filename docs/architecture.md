# アーキテクチャ

## アプリの全体像

フォルダーのドロップを受け、その直下のPICTファイルをPNGに変換するアプリである。画面は、メイン画面の1つだけである。

## レイヤーとパッケージ

ベースパッケージは`com.sosuisha.pict2png`である。依存の向きは`presentation → domain ← service`で、組み立ては`main`が行う。

| パッケージ | 役割 | 主なクラス |
|---|---|---|
| `domain.model` | 変換の結果 | `ConversionReport` |
| `domain.service` | 変換のインタフェース | `PictConverter` |
| `service` | `PictConverter`の実装 | `ImageIoPictConverter` |
| `presentation` | 画面の共通部分 | `View`、`WindowManager` |
| `presentation.screens.main` | メイン画面 | `MainView`、`MainViewModel` |
| `presentation.screens.alert` | 共通ダイアログ | `AlertDialog` |
| `main` | コンポジションルートと起動 | `App`、`Launcher` |

画面が1つで、画面をまたぐ状態がないため、AppModelは置いていない。

## 外部とのやり取り

- PICTの読み込みは、`javax.imageio`にTwelveMonkeysの`imageio-pict`を足して行う。JDKには、PICTを読む機能がない。
- PNGは、同じフォルダーの一時ファイルに書いてから、名前を変える。書き込みに失敗しても、壊れたPNGが残らない。
- 設定やデータは保存しない。

## 主な処理の流れ

1. `Launcher.main`が`App`を起動する。`App.start`は、未捕捉例外のハンドラを登録し、AtlantaFXのテーマを当て、`ImageIoPictConverter` → `MainViewModel` → `MainView`の順に組み立てて、メイン画面を開く。
2. フォルダーをドラッグすると、`MainView`が`MainViewModel.acceptsDrop`に尋ねる。フォルダーを含み、変換中でなければ受け付ける。
3. ドロップすると、`MainViewModel.convert`がフォルダーだけを選び、仮想スレッドで`PictConverter.convertFolders`を呼ぶ。結果の`ConversionReport`は、FXスレッドでメッセージに変わり、画面に出る。
4. 変換中の予期しない例外は、FXスレッドで投げ直され、`App`のハンドラが`AlertDialog`でスタックトレースを出す。

Windowsでは、画面を`StageStyle.EXTENDED`で開き、`HeaderBar`にタイトルを描く。
