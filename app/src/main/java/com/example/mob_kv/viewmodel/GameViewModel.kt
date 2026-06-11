package com.example.mob_kv.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mob_kv.NotificationHelper
import com.example.mob_kv.SoundManager
import com.example.mob_kv.data.GameEntry
import com.example.mob_kv.game.GameEngine
import com.example.mob_kv.game.GameState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

/**
 * AndroidViewModel is used (instead of ViewModel) so we
 * can access the application context for SensorManager.
 */
class GameViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val soundManager = SoundManager(application)
    private val engine = GameEngine(soundManager)

    // Expose engine state -> UI observes this via collectAsStateWithLifecycle
    val gameState: StateFlow<GameState> = engine.state

    private val sensorManager: SensorManager =
        application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val collection = FirebaseFirestore.getInstance().collection("gamedata")

    fun onScreenSize(width: Float, height: Float) {
        engine.setScreenSize(width, height)
    }

    // Game lifecycle
    fun startGame() {
        registerSensor()
        engine.start(viewModelScope)
    }

    fun pauseGame()  {
        engine.pause()
    }

    fun resumeGame() {
        engine.resume(viewModelScope)
    }

    fun quitGame() {
        engine.stop()
        unregisterSensor()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun submitScore(nickname: String, score: Int, onDone: () -> Unit) {
        viewModelScope.launch {

            val currentTopScore = collection
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(1)
                .get(Source.SERVER)
                .await()
                .toObjects(GameEntry::class.java)
                .firstOrNull()?.score ?: 0

            if (score > currentTopScore) {
                soundManager.playWin()
                NotificationHelper.notifyNewHighscore(
                    context = getApplication<Application>().applicationContext,
                    username = nickname,
                    newScore = score,
                    oldScore = currentTopScore
                )
            }

            val entry = GameEntry(nickname = nickname, score = score, playedAt = Date())
            try {
                collection.add(entry).await()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                unregisterSensor()
                onDone()
            }
        }
    }

    // Sensor

    private fun registerSensor() {
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME)
    }

    private fun unregisterSensor() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            engine.onTilt(
                x = -event.values[0],
                y = event.values[1]
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* unused */ }

    override fun onCleared() {
        super.onCleared()
        engine.stop()
        unregisterSensor()
    }
}