package com.example.mob_kv

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class SoundManager(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(5)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundLaser = soundPool.load(context, R.raw.laser_shoot, 1)
    private val soundDeath = soundPool.load(context, R.raw.death, 1)
    private val soundWin = soundPool.load(context, R.raw.win,1)

    fun playLaser() = soundPool.play(soundLaser, 0.5f, 0.5f, 0, 0, 1f)
    fun playDeath() = soundPool.play(soundDeath, 1f, 1f, 0, 0, 1f)
    fun playWin() = soundPool.play(soundWin, 1f, 1f, 0, 0, 1f)

}