# Sendbird UIKit Sample for Android Jetpack Compose

Sendbird UIKit for Android Jetpack Compose is a development kit with a declarative user interface that enables an easy and fast integration of standard chat features into new or existing client apps. This repository hosts the sample app that demonstrates the usage of Sendbird UIKit for Android Jetpack Compose.

You can find out more about Sendbird UIKit for Android Jetpack Compose at [UIKit for Android Jetpack Compose doc](https://sendbird.com/docs/uikit/v3/jetpack-compose/overview). If you need any help in resolving any issues or have questions, visit [our community](https://community.sendbird.com).

## Screenshots

<img src="screenshots/screenshots.jpeg" alt="Screenshot">

## How to use the sample app

To open the sample in Android Studio, simply clone the repository.

```
git clone git@github.com:sendbird/sendbird-uikit-sample-android-jetpack-compose.git
```

Open the repository root in Android Studio. It contains `settings.gradle.kts` and `gradlew`. Run the `uikit-compose-sample` configuration.

### Try the sample app with your data

To try messaging with the shared sample app, sign in as `sample-alice` on one device and `sample-bob` on another. Enter a nickname and leave **Access token** empty. When creating a group channel, you can only select other users listed in `SENDBIRD_SAMPLE_USER_IDS`. Use test data only. Other people can access these accounts and messages.

For your own app, create a test application in the [Sendbird Dashboard](https://dashboard.sendbird.com). On the sign-in screen, enter your test application ID and tap **Save**. The app closes to apply the change. Reopen it before entering your credentials.

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Create two test users, `sample-alice` and `sample-bob`, with an access token in a test application:

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create the two users, and issue an access token for each user.
- **With the [Sendbird Client Plugin](https://tools.docs.sendbird.com/plugins/client)** for Claude Code or Codex, [install the plugins and sign in](#build-with-claude-code-or-codex). Replace `YOUR_APP_ID` with your test app ID, then ask the plugin in an interactive session:

  > In test app `YOUR_APP_ID`, create `sample-alice` and `sample-bob`. For existing users, ask before issuing new tokens. Save each access token to a separate private file under `.sendbird-client/sample-users/` and tell me the paths. Keep tokens out of chat and Git. Leave the code and app settings unchanged.

  Confirm the target app before approving. Copy the `access_token` field from each file to the matching device and delete the files after testing.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

If you chose the CLI, create only missing users. If a user already exists, use their saved token or issue a new one in the dashboard. Each output path must be new. Replace `YOUR_ORG_ID` and `YOUR_APP_ID` in the next commands. Use a test app. Each command saves the new user’s `access_token` in a private file. Delete the files after testing.

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id sample-alice --nickname sample-alice --issue-access-token true --secret-output ~/sample-alice.json --yes
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id sample-bob --nickname sample-bob --issue-access-token true --secret-output ~/sample-bob.json --yes
```

Enter one user’s ID, access token, and nickname on the sign-in screen. To chat between the two, sign in as the other user on a second device or emulator. The sample saves the token on the device and signs in automatically after the app restarts. Signing out deletes it.

The sample stores the access token in app-private preferences for convenience. **In production, obtain user tokens from your server**, which issues them through the Platform API. Follow your app’s secure storage policy and renew expired tokens through your server. Never embed a Platform API token in the app.

**Keep retrieving the user list from the SDK off.** This is also the default (**Settings > Application > Security > Access control list > Allow retrieving user list**). When you create a channel or invite users, the sample shows only the test users in `SENDBIRD_SAMPLE_USER_IDS` in [`gradle.properties`](gradle.properties), not all users of the application. The default is `sample-alice,sample-bob`. To use other test users, list their user IDs, separated by commas, and build the app again. The users must exist in your application. Never put an access token in this file.

In production, get the users that a user can chat with from your own server.

> **Note**: Before you launch your app, make sure that **Access token permission** is **Deny login**, **Allow retrieving user list** is off unless your app needs it, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

### Troubleshooting

- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **The user list is empty.** Check the IDs in `SENDBIRD_SAMPLE_USER_IDS` in `gradle.properties` and rebuild. The picker excludes your own ID.
- **You want to invite a third user.** Create `sample-charlie` in the same test app, set `SENDBIRD_SAMPLE_USER_IDS=sample-alice,sample-bob,sample-charlie`, and rebuild. Create a channel with Alice and Bob, then invite Charlie.

## Build with Claude Code or Codex

> **Already added the Sendbird marketplace?** If it points to `sendbird/sendbird-plugins`, skip the marketplace add command below. If it points to an older source, remove that source with `claude plugin marketplace remove sendbird` or `codex plugin marketplace remove sendbird` before adding the current one. See the [plugin installation guide](https://tools.docs.sendbird.com/plugins/client).

The [Sendbird Client Plugin](https://tools.docs.sendbird.com/plugins/client) is Sendbird's official plugin for Claude Code and Codex. It adds Sendbird Chat, UIKit, and Calls (1-to-1 voice and video calls) to iOS, Android, React, and React Native apps, writing code from Sendbird documentation and the Sendbird SDK installed in your project. Its source is at [sendbird/sendbird-client-plugin](https://github.com/sendbird/sendbird-client-plugin).

The [Sendbird CLI plugin](https://tools.docs.sendbird.com/plugins/cli) signs you in to Sendbird and manages your apps, users, and channels, and the Client Plugin can take the App ID from the app you choose there. The CLI plugin needs Node.js, and its setup installs the Sendbird CLI with npm if it is missing. See the [CLI plugin guide](https://tools.docs.sendbird.com/plugins/cli) for the supported Node.js versions.

In Claude Code:

```bash
claude plugin marketplace add sendbird/sendbird-plugins
claude plugin install sendbird-client@sendbird
claude plugin install sendbird-cli@sendbird
```

Open this sample's folder in a new session and run `/sendbird-cli:sendbird-setup` to sign in and choose your app. Then ask for a feature, for example "set up push notifications".

In Codex:

```bash
codex plugin marketplace add sendbird/sendbird-plugins
codex plugin add sendbird-client@sendbird
codex plugin add sendbird-cli@sendbird
```

Start a new session. When Codex shows **Hooks need review**, choose **Review hooks**, check what each hook runs, and press `t` to trust them. Then call `$sendbird-cli:sendbird-setup` in this sample's folder to sign in and choose your app, and ask for a feature, for example "set up push notifications".

The Client Plugin runs local shell scripts as hooks. Review [What runs on your machine](https://github.com/sendbird/sendbird-client-plugin#what-runs-on-your-machine) before installing.

## License

```
MIT License

Copyright (c) 2021 Sendbird

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
