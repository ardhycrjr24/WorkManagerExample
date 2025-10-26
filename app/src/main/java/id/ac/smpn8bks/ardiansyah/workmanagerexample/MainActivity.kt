package id.ac.smpn8bks.ardiansyah.workmanagerexample

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import id.ac.smpn8bks.ardiansyah.workmanagerexample.databinding.ActivityMainBinding
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val workManager by lazy { WorkManager.getInstance(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 🔹 Tombol Start Download
        binding.btnImageDownload.setOnClickListener {
            startWork()
        }

        // 🔹 Tombol Query Info
        binding.btnQueryWork.setOnClickListener {
            queryWorkInfo()
        }
    }

    private fun startWork() {
        // Tampilkan tampilan progress
        binding.downloadLayout.visibility = View.GONE
        binding.animationView.visibility = View.VISIBLE
        binding.tvProgress.visibility = View.VISIBLE

        // Data input ke Worker
        val inputData = workDataOf(LoopWorker.COUNTER to 10)

        // Constraints sederhana (tidak butuh internet)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(false)
            .build()

        // Work Request
        val workRequest = OneTimeWorkRequestBuilder<LoopWorker>()
            .setInputData(inputData)
            .setConstraints(constraints)
            .addTag("imageWork")
            .build()

        // Jalankan WorkManager
        workManager.enqueueUniqueWork(
            "oneTimeImageDownload",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        // Amati progress
        observeWork(workRequest.id)
    }

    private fun observeWork(id: UUID) {
        workManager.getWorkInfoByIdLiveData(id).observe(this) { info ->
            if (info != null) {
                val progress = info.progress.getInt(LoopWorker.PROGRESS, 0)
                binding.tvProgress.text = "Progress $progress%"

                if (info.state == WorkInfo.State.SUCCEEDED) {
                    // Setelah selesai
                    binding.animationView.visibility = View.GONE
                    binding.tvProgress.visibility = View.GONE
                    binding.downloadLayout.visibility = View.VISIBLE
                    binding.btnImageDownload.visibility = View.GONE
                    binding.btnQueryWork.visibility = View.VISIBLE

                    val message = info.outputData.getString(LoopWorker.MESSAGE)
                    Toast.makeText(this, message ?: "Download selesai!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun queryWorkInfo() {
        val query = WorkQuery.Builder
            .fromTags(listOf("imageWork"))
            .addStates(listOf(WorkInfo.State.SUCCEEDED))
            .build()

        workManager.getWorkInfosLiveData(query).observe(this) {
            binding.tvWorkInfo.visibility = View.VISIBLE
            binding.tvWorkInfo.text = "Work Manager Completed ${it.size} task"
        }
    }
}
