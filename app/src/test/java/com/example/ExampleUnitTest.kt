package com.example

import com.example.data.repository.VoiceRoomRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

  @Test
  fun testRealtimeProfileUpdateSyncsToSeatsAndRooms() = runTest {
    val testScope = TestScope(StandardTestDispatcher(testScheduler))
    val repository = VoiceRoomRepository(testScope)

    val initialUser = repository.currentUser.value
    assertEquals("Toxic 🔥", initialUser.name)

    // Join room to test seat synchronization
    repository.joinRoom(repository.chatRooms.value[0])

    // Update profile
    repository.updateUserProfile(
      newName = "John Wick 🔥",
      newAvatarUrl = "avatar_user_default_1787818140452",
      newBio = "Living in realtime"
    )

    val updatedUser = repository.currentUser.value
    assertEquals("John Wick 🔥", updatedUser.name)
    assertEquals("Living in realtime", updatedUser.bio)

    // Check host seat updated in current room
    val hostSeat = repository.seats.value[0]
    assertEquals("John Wick 🔥", hostSeat.user?.name)
  }

  @Test
  fun testRealtimeBackgroundUpdate() = runTest {
    val testScope = TestScope(StandardTestDispatcher(testScheduler))
    val repository = VoiceRoomRepository(testScope)

    // Join first room
    repository.joinRoom(repository.chatRooms.value[0])

    val initialBg = repository.currentRoom.value?.backgroundRes
    assertEquals("bg_sports_car_1787818117838", initialBg)

    repository.updateRoomBackground("bg_cosmic_space_1787818162655")

    val updatedBg = repository.currentRoom.value?.backgroundRes
    assertEquals("bg_cosmic_space_1787818162655", updatedBg)

    // Test custom uploaded photo URI
    repository.updateRoomBackground("content://media/external/images/media/12345")
    assertEquals("content://media/external/images/media/12345", repository.currentRoom.value?.backgroundRes)
  }

  @Test
  fun testCustomPhotoAvatarUpload() = runTest {
    val testScope = TestScope(StandardTestDispatcher(testScheduler))
    val repository = VoiceRoomRepository(testScope)

    repository.joinRoom(repository.chatRooms.value[0])

    val customPhotoUri = "content://media/external/images/media/9999"
    repository.updateUserProfile("Star Master", customPhotoUri, "Realtime Voice")

    assertEquals(customPhotoUri, repository.currentUser.value.avatarUrl)
    assertEquals(customPhotoUri, repository.seats.value[0].user?.avatarUrl)
    assertEquals(customPhotoUri, repository.chatRooms.value[0].hostAvatar)
  }

  @Test
  fun testDeleteRoomRemovesFromList() = runTest {
    val testScope = TestScope(StandardTestDispatcher(testScheduler))
    val repository = VoiceRoomRepository(testScope)

    val roomsBefore = repository.chatRooms.value.size
    assertTrue(roomsBefore > 0)

    val targetRoomId = repository.chatRooms.value[0].id
    repository.deleteRoom(targetRoomId)

    val roomsAfter = repository.chatRooms.value.size
    assertEquals(roomsBefore - 1, roomsAfter)
    assertNull(repository.chatRooms.value.find { it.id == targetRoomId })
  }
}


