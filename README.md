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

Then, check out from the main branch and open the `uikit-compose-sample/` directory in Android Studio.

### Try the sample app with your data

If you would like to try the sample app specifically fit to your usage, you can do so by replacing the default sample app ID with yours, which you can obtain by [creating your Sendbird application from the dashboard](https://sendbird.com/docs/chat/v4/android/quickstart/send-first-message#3-install-and-configure-the-chat-sdk-4-step-1-create-a-sendbird-application-from-your-dashboard). Furthermore, you could also add data of your choice on the dashboard to test. This will allow you to experience the sample app with data from your Sendbird application.

For security, signing in without a token and retrieving the user list are turned off by default in new Sendbird applications. The sample app signs in with a user ID only and shows the user list when you create a channel or invite users. In the dashboard, go to **Settings > Application > Security** of your **test application** and change these settings if they are different:

- **Access token permission**: **Read & Write**. Otherwise, signing in without a token fails or new users aren't created.
- **Access control list** > **Allow retrieving user list**: on. Otherwise, the screens that show the user list can't load it.

You can also change these settings with the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart) 0.7.0 or later, which requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x). `sendbird setup` signs you in and lets you select an organization and an application. Select your **test application** and save it as the default, because the next commands change the selected application:

```bash
npm install -g @sendbird/cli@latest
sendbird setup
sendbird app auth-policy set --guest-user-policy 0 --yes
sendbird app sdk-acl set --allow-user-list-from-sdk true --yes
```

To turn these settings off again, run the last two commands with `--guest-user-policy 2` and `--allow-user-list-from-sdk false`.

A user that has been issued an access or session token always needs the token, so sign in with a user ID that has none.

> **Note**: These settings are for testing only. Before you launch your app, set **Access token permission** to **Deny login**, turn off **Allow retrieving user list** unless your app needs it, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

## Build with Claude Code or Codex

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
