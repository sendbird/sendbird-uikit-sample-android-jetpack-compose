package com.sendbird.uikit.compose.sample.users

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import com.sendbird.android.params.ApplicationUserListQueryParams
import com.sendbird.uikit.compose.channels.group.creation.ChannelCreationScreen
import com.sendbird.uikit.compose.channels.group.creation.ChannelCreationViewModel
import com.sendbird.uikit.compose.channels.group.creation.ChannelCreationViewModelContract
import com.sendbird.uikit.compose.channels.group.invitation.UserInvitationScreen
import com.sendbird.uikit.compose.channels.group.invitation.UserInvitationViewModel
import com.sendbird.uikit.compose.channels.group.invitation.UserInvitationViewModelContract
import com.sendbird.uikit.core.data.model.channel.ChatGroupChannel
import com.sendbird.uikit.core.data.model.screen.ChannelCreationScreenResource
import com.sendbird.uikit.core.data.model.screen.ScreenResourceResult
import com.sendbird.uikit.core.data.model.screen.UserInvitationScreenResource
import com.sendbird.uikit.core.data.model.user.ChatUser
import com.sendbird.uikit.core.data.model.user.UikitUser
import com.sendbird.uikit.core.data.repository.ChannelCreationScreenResourceRepository
import com.sendbird.uikit.core.data.repository.DefaultChannelCreationScreenResourceRepository
import com.sendbird.uikit.core.data.repository.DefaultUserInvitationScreenResourceRepository
import com.sendbird.uikit.core.data.repository.UserInvitationScreenResourceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** UIKit's channel creation screen with [SampleUsers] instead of all users of the application. */
@Composable
fun SampleChannelCreationScreen(navController: NavController) {
    val model = viewModel<ChannelCreationViewModel>(
        factory = viewModelFactory {
            initializer { ChannelCreationViewModel(SampleChannelCreationRepository(), createSavedStateHandle()) }
        }
    )
    val contract = remember(model) {
        object : ChannelCreationViewModelContract by model {
            override val userListState: StateFlow<List<UikitUser>> = MutableStateFlow(SampleUsers.others())
        }
    }
    ChannelCreationScreen(navController = navController, viewModelContract = contract)
}

/** Keep the UIKit view model scoped to the navigation entry and customize only its user list. */
@Composable
fun SampleUserInvitationScreen(navController: NavController, channelUrl: String) {
    val model = viewModel<UserInvitationViewModel>(
        factory = viewModelFactory {
            initializer { UserInvitationViewModel(SampleUserInvitationRepository(channelUrl), createSavedStateHandle()) }
        }
    )
    val contract = remember(model) {
        object : UserInvitationViewModelContract by model {
            override val userListState: StateFlow<List<UikitUser>> = MutableStateFlow(SampleUsers.others())
        }
    }
    UserInvitationScreen(navController = navController, channelUrl = channelUrl, viewModelContract = contract)
}

/** Creates channels like UIKit's default repository, but never retrieves the user list. */
private class SampleChannelCreationRepository :
    ChannelCreationScreenResourceRepository by DefaultChannelCreationScreenResourceRepository() {
    override fun prepare(): Flow<ScreenResourceResult<ChannelCreationScreenResource>> = flowOf(
        ScreenResourceResult.Success(
            object : ChannelCreationScreenResource {
                override val users: Flow<List<ChatUser>> = flowOf(emptyList())
            }
        )
    )

    override suspend fun loadMore() = Unit
}

/**
 * Loads the channel and invites users like UIKit's default repository. That repository requests the
 * first page of users as soon as it opens, so the request is limited to the test users. The result is
 * not used, so the screen works when Sendbird refuses the request.
 */
private class SampleUserInvitationRepository(
    channelUrl: String,
    private val uikitRepository: UserInvitationScreenResourceRepository = DefaultUserInvitationScreenResourceRepository(
        channelUrl,
        ApplicationUserListQueryParams(userIdsFilter = SampleUsers.userIds)
    )
) : UserInvitationScreenResourceRepository by uikitRepository {
    override fun prepare(): Flow<ScreenResourceResult<UserInvitationScreenResource>> =
        uikitRepository.prepare().map { result ->
            if (result is ScreenResourceResult.Success) {
                ScreenResourceResult.Success(ChannelOnlyResource(result.data.channel))
            } else {
                result
            }
        }

    override suspend fun loadMore() = Unit
}

private class ChannelOnlyResource(override val channel: Flow<ChatGroupChannel>) : UserInvitationScreenResource {
    override val users: Flow<List<ChatUser>> = flowOf(emptyList())
}
