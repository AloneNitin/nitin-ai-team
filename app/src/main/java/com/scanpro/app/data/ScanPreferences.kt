package com.scanpro.app.data
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
private val Context.scanPrefs by preferencesDataStore(name="scanpro_settings")
class ScanPreferences(private val context:Context){
 private val filterKey=stringPreferencesKey("default_filter")
 private val formatKey=stringPreferencesKey("default_format")
 private val languageKey=stringPreferencesKey("language")
 private val autoKey=booleanPreferencesKey("auto_capture")
 val settings=context.scanPrefs.data.map{p->ScanSettings(p[filterKey]?: "Color",p[formatKey]?: "PDF",p[languageKey]?: "English",p[autoKey]?:true)}
 suspend fun update(value:ScanSettings){context.scanPrefs.edit{p->p[filterKey]=value.filter;p[formatKey]=value.format;p[languageKey]=value.language;p[autoKey]=value.autoCapture}}
}
data class ScanSettings(val filter:String="Color",val format:String="PDF",val language:String="English",val autoCapture:Boolean=true)