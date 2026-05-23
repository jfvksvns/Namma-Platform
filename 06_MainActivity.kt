package com.namma.platform

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerStation: Spinner
    private lateinit var recyclerTrains: RecyclerView
    private lateinit var ttsHelper: TTSHelper
    private lateinit var trainAdapter: TrainAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyStateText: TextView
    private lateinit var errorText: TextView
    private lateinit var helpButton: Button

    private lateinit var viewModel: RailwayTrainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this).get(RailwayTrainViewModel::class.java)

        // Initialize TTS
        ttsHelper = TTSHelper(this)

        // Initialize views
        initializeViews()

        // Load initial data
        viewModel.loadStationsData(this)

        // Observe ViewModel data
        observeData()

        // Setup listeners
        setupListeners()
    }

    private fun initializeViews() {
        spinnerStation = findViewById(R.id.spinnerStation)
        recyclerTrains = findViewById(R.id.recyclerTrains)
        progressBar = findViewById(R.id.progressBar)
        emptyStateText = findViewById(R.id.emptyStateText)
        errorText = findViewById(R.id.errorText)
        helpButton = findViewById(R.id.helpButton)

        recyclerTrains.layoutManager = LinearLayoutManager(this)
    }

    private fun observeData() {
        // Observe loading state
        viewModel.loadingState.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe error messages
        viewModel.errorMessage.observe(this) { errorMsg ->
            if (errorMsg.isNotEmpty()) {
                errorText.visibility = View.VISIBLE
                errorText.text = errorMsg
                Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show()
            } else {
                errorText.visibility = View.GONE
            }
        }

        // Observe station list
        viewModel.stationList.observe(this) { stations ->
            if (stations.isNotEmpty()) {
                setupStationSpinner(stations)
            }
        }

        // Observe train list
        viewModel.trainList.observe(this) { trains ->
            if (trains.isEmpty()) {
                emptyStateText.visibility = View.VISIBLE
                recyclerTrains.visibility = View.GONE
            } else {
                emptyStateText.visibility = View.GONE
                recyclerTrains.visibility = View.VISIBLE
                
                trainAdapter = TrainAdapter(trains) { train ->
                    announceTrain(train)
                }
                recyclerTrains.adapter = trainAdapter
            }
        }
    }

    private fun setupStationSpinner(stationNames: List<String>) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            stationNames
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStation.adapter = adapter

        spinnerStation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedStation = stationNames[position]
                viewModel.loadTrainsForStation(selectedStation)
                
                // Announce station selection
                ttsHelper.speak("ನೀವು ಆಯ್ಕೆ ಮಾಡಿದ್ದು $selectedStation ಇದೆ. ಪ್ರತಿಕ್ಷಿಸಿ.")
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun announceTrain(train: TrainInfo) {
        val coachText = when {
            train.coaches.contains("General") -> "ಜನರಲ್ ಕೋಚ್ ಲಭ್ಯವಿದೆ."
            else -> "ಕೋಚ್ ಮಾಹಿತಿ ಲಭ್ಯವಿದೆ."
        }
        
        val announcement = "ಗಮನಿಸಿ. ${train.name} ರೈಲು, " +
                "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ನಂಬರ್ ${train.platform} ನಲ್ಲಿ ಬರಲಿದೆ. " +
                "ಆಗಮನ ಸಮಯ ${train.time}. " +
                coachText
        
        ttsHelper.speak(announcement)
    }

    private fun setupListeners() {
        helpButton.setOnClickListener {
            val helpText = "ಇದು ಬೇರಲೂರು ಇಬಿ ಹಮಿ ನಿರ್ದಿಷ್ಟ ರೈಲ್ಲೆ ರೈಲು ಗೈಡ್. " +
                    "ಒಂದು ನಿಲ್ದಾಣವನ್ನು ಆರಿಸಿ ಮತ್ತು ಮುಂದಿನ ಮೂರು ರೈಲುಗಳನ್ನು ನೋಡಿ. " +
                    "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ನಂಬರ್ ಮತ್ತು ಕೋಚ್ ವಿವರಣೆಗಳು ಲಭ್ಯವಿದೆ."
            ttsHelper.speak(helpText)
        }
    }

    override fun onDestroy() {
        ttsHelper.shutdown()
        super.onDestroy()
    }

    override fun onPause() {
        ttsHelper.stop()
        super.onPause()
    }
}
