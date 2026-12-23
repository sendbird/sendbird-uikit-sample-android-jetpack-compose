package com.sendbird.uikit.compose.sample.users

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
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
    ChannelCreationScreen(
        navController = navController,
        viewModelContract = viewModel<SampleChannelCreationViewModel>(factory = SampleChannelCreationViewModel.Factory)
    )
}

/** UIKit's user invitation screen with [SampleUsers] instead of all users of the application. */
@Composable
fun SampleUserInvitationScreen(navController: NavController, channelUrl: String) {
    UserInvitationScreen(
        navController = navController,
        channelUrl = channelUrl,
        viewModelContract = viewModel<SampleUserInvitationViewModel>(
            factory = SampleUserInvitationViewModel.factory(channelUrl)
        )
    )
}

/** UIKit's view model creates the channel. Only the user list is replaced. */
private class SampleChannelCreationViewModel(
    uikitViewModel: ChannelCreationViewModelContract
) : ViewModel(), ChannelCreationViewModelContract by uikitViewModel {
    override val userListState: StateFlow<List<UikitUser>> = MutableStateFlow(SampleUsers.others())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SampleChannelCreationViewModel(
                    ChannelCreationViewModel(SampleChannelCreationRepository(), createSavedStateHandle())
                )
            }
        }
    }
}

/** UIKit's view model invites the users. Only the user list is replaced. */
private class SampleUserInvitationViewModel(
    uikitViewModel: UserInvitationViewModelContract
) : ViewModel(), UserInvitationViewModelContract by uikitViewModel {
    override val userListState: StateFlow<List<UikitUser>> = MutableStateFlow(SampleUsers.others())

    companion object {
        fun factory(channelUrl: String) = viewModelFactory {
            initializer {
                SampleUserInvitationViewModel(
                    UserInvitationViewModel(SampleUserInvitationRepository(channelUrl), createSavedStateHandle())
                )
            }
        }
    }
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
