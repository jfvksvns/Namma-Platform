package com.namma.platform

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.json.JSONArray
import org.json.JSONObject

class RailwayTrainViewModel : ViewModel() {

    private val _trainList = MutableLiveData<List<TrainInfo>>()
    val trainList: LiveData<List<TrainInfo>> = _trainList

    private val _stationList = MutableLiveData<List<String>>()
    val stationList: LiveData<List<String>> = _stationList

    private val _loadingState = MutableLiveData<Boolean>()
    val loadingState: LiveData<Boolean> = _loadingState

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private var stationsData: JSONObject = JSONObject()

    fun loadStationsData(context: Context) {
        try {
            _loadingState.value = true
            val json = context.assets.open("stations.json").bufferedReader().use { it.readText() }
            stationsData = JSONObject(json)
            
            val stations = mutableListOf<String>()
            val keys = stationsData.keys()
            while (keys.hasNext()) {
                stations.add(keys.next())
            }
            stations.sort()
            _stationList.value = stations
            _loadingState.value = false
        } catch (e: Exception) {
            _loadingState.value = false
            _errorMessage.value = "Failed to load station data: ${e.message}"
        }
    }

    fun loadTrainsForStation(stationName: String) {
        try {
            _loadingState.value = true
            
            val stationObj = stationsData.optJSONObject(stationName)
            if (stationObj == null) {
                _trainList.value = emptyList()
                _loadingState.value = false
                return
            }

            val trainsArray = stationObj.optJSONArray("trains") ?: JSONArray()
            val trainList = mutableListOf<TrainInfo>()

            for (i in 0 until minOf(3, trainsArray.length())) {
                try {
                    val trainJson = trainsArray.getJSONObject(i)
                    val coaches = mutableListOf<String>()
                    val coachArray = trainJson.optJSONArray("coaches") ?: JSONArray()
                    
                    for (j in 0 until coachArray.length()) {
                        coaches.add(coachArray.getString(j))
                    }

                    trainList.add(
                        TrainInfo(
                            name = trainJson.getString("name"),
                            platform = trainJson.getString("platform"),
                            time = trainJson.getString("time"),
                            coaches = coaches
                        )
                    )
                } catch (e: Exception) {
                    // Skip this train if there's an error parsing it
                    continue
                }
            }

            _trainList.value = trainList
            _loadingState.value = false
        } catch (e: Exception) {
            _loadingState.value = false
            _errorMessage.value = "Error loading trains: ${e.message}"
            _trainList.value = emptyList()
        }
    }
}
