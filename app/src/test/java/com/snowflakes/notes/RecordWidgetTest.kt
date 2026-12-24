package com.snowflakes.notes

import android.appwidget.AppWidgetManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import br.luan.familia.R
import com.snowflakes.notes.recording.RecordWidget
import com.snowflakes.notes.recording.RecordingManager
import com.snowflakes.notes.recording.RecordingState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** O widget mostra, na tela inicial, se há uma gravação em andamento. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "xhdpi")
class RecordWidgetTest {
    private val context = RuntimeEnvironment.getApplication()

    @After fun stop() = RecordingManager.set(RecordingState())

    @Test fun showsWhileRecording() {
        val widgets = shadowOf(AppWidgetManager.getInstance(context))
        val id = widgets.createWidget(RecordWidget::class.java, R.layout.familia_widget)

        fun view(): View = widgets.getViewFor(id)
        assertEquals("Gravar reunião", view().findViewById<View>(R.id.familia_widget).contentDescription)
        draw(view(), "9_widget_parado")

        RecordingManager.set(RecordingState(meetingId = 1))
        RecordWidget().refresh(context)
        assertEquals("Gravando. Abrir a nota", view().findViewById<View>(R.id.familia_widget).contentDescription)
        draw(view(), "9_widget_gravando")

        RecordingManager.set(RecordingState())
        RecordWidget().refresh(context)
        assertEquals("Gravar reunião", view().findViewById<View>(R.id.familia_widget).contentDescription)
    }

    private fun draw(view: View, name: String) {
        val side = View.MeasureSpec.makeMeasureSpec(SIDE, View.MeasureSpec.EXACTLY)
        view.measure(side, side)
        view.layout(0, 0, SIDE, SIDE)
        val bitmap = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        File("build/screenshots").apply { mkdirs() }.resolve("$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val SIDE = 200
    }
}
