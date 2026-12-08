# AWS S3 Sandbox

Spring BootのAPIからLocalStack上のS3へテキストを保存するサンプルです。

## 1. LocalStackをDockerで起動

Docker Desktopを起動し、リポジトリのルートでLocalStackの認証トークンを`.env`に設定します。
トークンはLocalStack Cloudのアカウントで取得してください。`.env`はGitに登録せず、共有もしないでください。

```env
LOCALSTACK_AUTH_TOKEN=取得したトークン
```

`.env`を作成したら、LocalStackを起動します。

```sh
docker compose up -d
```

起動状態は次のコマンドで確認できます。

```sh
docker compose ps
```

LocalStackは`http://localhost:4566`で起動し、S3を有効にしています。

## 2. APIを起動してリクエストを送信

別のターミナルでSpring Bootアプリケーションを起動します。

```sh
./gradlew bootRun
```

さらに別のターミナルからJSONを送信します。`title`がオブジェクト名、`text`がファイルの内容になります。

```sh
curl -X POST http://localhost:8080/api/s3/upload \
  -H "Content-Type: application/json" \
  -d '{"title":"タイトル","text":"こんにちは"}'
```

成功すると、保存先を含む次のJSONが返ります。

```json
{"bucket":"sandbox-bucket","key":"タイトル.txt"}
```

## 3. LocalStack Web UIで確認

[LocalStack Resources](https://app.localstack.cloud/inst/default/resources)を開き、LocalStack Cloudにログインします。
Resources画面でS3の`sandbox-bucket`を開き、オブジェクト`タイトル.txt`が登録されていることを確認します。

## 停止

LocalStackを停止するには、リポジトリのルートで実行します。

```sh
docker compose down
```
