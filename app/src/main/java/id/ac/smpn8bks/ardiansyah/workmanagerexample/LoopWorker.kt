package id.ac.smpn8bks.ardiansyah.workmanagerexample

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class LoopWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    private val TAG = "LoopWorker"

    companion object {
        const val COUNTER = "counter"
        const val PROGRESS = "progress"
        const val MESSAGE = "message"
    }

    override suspend fun doWork(): Result {
        val counter = inputData.getInt(COUNTER, 10)
        Log.d(TAG, "Start counting...")
        val step = 100 / counter

        for (i in 1..counter) {
            setProgress(workDataOf(PROGRESS to (i * step)))
            delay(500) // jeda 0.5 detik biar animasi halus
        }

        val outputData = workDataOf(MESSAGE to "Finish counter!")
        return Result.success(outputData)
    }
}
