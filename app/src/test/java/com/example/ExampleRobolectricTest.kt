package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.MelavanMode
import com.example.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("મેળવણ કેલ્ક્યુલેટર", appName)
  }

  @Test
  fun `verify melavan lowering touch calculation`() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = MainViewModel(app)
    vm.melavanMode.value = MelavanMode.LOWER_TOUCH
    vm.melavanInitialWeight.value = "100"
    vm.melavanInitialTouch.value = "99.50"
    vm.melavanTargetTouch.value = "91.60"

    val result = vm.calculateMelavanResult()
    assertNotNull(result)
    // 100 * (99.50 / 91.60 - 1) = 8.624454...
    assertEquals(8.624, result!!.melavanToAdd, 0.01)
    assertEquals(108.624, result.finalTotalWeight, 0.01)
  }
}
