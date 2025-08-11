EN/📸 TextLab

A simple Android app for adding text captions to photos and stories (Instagram and Google Photos).

🚀 Features

Add text to images

Choose fonts (including custom ones)

Load/save photos

Works offline

Minimalist, fast, and user-friendly interface

📦 Requirements

Android Studio Giraffe 2022.3.1 or newer

Android SDK 35+

Java 11

Compose UI support

🔧 Building the project

Clone the repository:

git clone https://github.com/username/TextLab.git
Open the project in Android Studio.

Add the textlab folder as a module or open it as a project in Android Studio to work with the app code.

Wait for Gradle to sync.

Build the APK:

./gradlew assembleDebug
The APK file will appear at:

app/build/outputs/apk/debug/app-debug.apk
📱 Installing the APK

Via Android Studio (Run ▶)

Or manually via ADB:


adb install app/build/outputs/apk/debug/app-debug.apk
🌐 Server (for storing custom fonts)

Open the folder text_fonts_server (or the folder where the server code is located) in VS Code.

In the terminal, run:

uvicorn main:app --reload
Open in a browser: http://127.0.0.1:8000 — the font server will be available.

📜 License
Copyright © 2025 TextLab Team (A. Esenzholov — aka me).

Allowed:

To copy, run, modify, port, rebuild, and brag to your friends.

To use for peaceful, creative, and not-so-peaceful (but non-criminal) purposes.

To put your own logo and claim you made it — but your conscience might bite you.

Forbidden:

To sell this code for outrageous money unless you invite the author to share profits.

To rename the project as “Better than TextLab” (that would hurt).

To upload to Play Store without testing on your own cat.

If you use it — you accept these terms.
If not — well, you’re missing out. (Just kidding)
---------------------------------------------------------------------------------
RU/📸 **TextLab**

Простое Android-приложение для создания текстовых надписей на фото и сторис (Instagram и Google Фото).

---

🚀 **Возможности**

* Добавление текста на изображения
* Выбор шрифтов (в том числе пользовательских)
* Загрузка/сохранение фото
* Работа в оффлайне
* Минимализм — быстрый и удобный интерфейс

---

📦 **Требования**

* Android Studio Giraffe 2022.3.1 или новее
* Android SDK 35+
* Java 11
* Поддержка Compose UI

---

🔧 **Сборка проекта**

1. Клонируйте репозиторий:

   ```
   git clone https://github.com/username/TextLab.git
   ```
2. Откройте проект в Android Studio.
3. **Добавьте папку `textlab` как модуль или откройте её как проект в Android Studio**, чтобы работать с кодом приложения.
4. Дождитесь синхронизации Gradle.
5. Соберите APK:

   ```
   ./gradlew assembleDebug
   ```
6. Файл APK появится в:

   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

---

📱 **Установка APK**

* Через Android Studio (Run ▶)
* Или вручную через ADB:

  ```
  adb install app/build/outputs/apk/debug/app-debug.apk
  ```

---

🌐 **Сервер (для хранения пользовательских шрифтов)**

Откройте папку `text_fonts_server` (или ту папку, где лежит серверный код) в VS Code.

В терминале выполните:

```
uvicorn main:app --reload
```

Откройте в браузере [http://127.0.0.1:8000](http://127.0.0.1:8000) — сервер для шрифтов будет доступен.

---

## 📜 **Лицензия**

Copyright © 2025 TextLab Team (А. Есенжолов — то есть я).

Разрешается:

* Копировать, запускать, модифицировать, портировать, пересобирать и хвастаться перед друзьями.
* Использовать в мирных, творческих и немирных (но не криминальных) целях.
* Ставить свой логотип и говорить, что сделали сами — но совесть пусть покусает.

Запрещается:

* Продавать этот код за баснословные деньги, если не позвали автора в долю.
* Переименовывать проект в «Лучше чем TextLab» (обидно же будет).
* Заливать в Play Store, если не протестировали на своём коте.

Пользуешься — значит принимаешь условия.
Не пользуешься — ну и ладно, но ты многое теряешь. (Шутка)

----------------------------------------------------------------------------------
