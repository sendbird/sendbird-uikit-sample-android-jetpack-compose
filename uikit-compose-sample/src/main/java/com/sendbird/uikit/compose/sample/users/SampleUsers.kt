package com.sendbird.uikit.compose.sample.users

import com.sendbird.android.SendbirdChat
import com.sendbird.uikit.compose.sample.BuildConfig
import com.sendbird.uikit.core.data.model.user.CustomizableUser
import com.sendbird.uikit.core.data.model.user.UikitUser

/**
 * The test users shown when you create a channel or invite users, from SENDBIRD_SAMPLE_USER_IDS in gradle.properties.
 *
 * The sample doesn't ask Sendbird for the users of the application: retrieving the user list from the
 * SDK is off by default, and it should stay off, because while it is on, anyone who has the
 * application ID can list your users. In production, get the users that a user can chat with, such
 * as friends or support agents, from your own server.
 */
object SampleUsers {
    private val userIds: List<String> = BuildConfig.SENDBIRD_SAMPLE_USER_IDS
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    /** The test users without the signed-in user. */
    fun others(): List<UikitUser> {
        val myUserId = SendbirdChat.currentUser?.userId
        return userIds.filter { it != myUserId }.map(::SampleUser)
    }

    private data class SampleUser(override val userId: String) : CustomizableUser {
        override val nickname: String = userId
        override val profileUrl: String? = null
    }
}
