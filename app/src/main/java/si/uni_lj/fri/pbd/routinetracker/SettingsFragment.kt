package si.uni_lj.fri.pbd.routinetracker

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import si.uni_lj.fri.pbd.routinetracker.data.RoutinesDatabase

class SettingsFragment : PreferenceFragmentCompat(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)
    }

    override fun onResume() {
        super.onResume()
        PreferenceManager.getDefaultSharedPreferences(requireContext())
            .registerOnSharedPreferenceChangeListener(this)
    }

    override fun onPause() {
        super.onPause()
        PreferenceManager.getDefaultSharedPreferences(requireContext())
            .unregisterOnSharedPreferenceChangeListener(this)
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        if (key == "notifications_enabled" || key == "advance_time") {
            val dao = RoutinesDatabase.getDatabase(requireContext()).routineDao()

            runBlocking {
                val routines = dao.getAllRoutines().first()
                for (routine in routines) {
                    NotificationScheduler.cancelNotification(requireContext(), routine)
                    NotificationScheduler.scheduleNotification(requireContext(), routine)
                }
            }
        }
    }

    override fun onPreferenceTreeClick(preference: androidx.preference.Preference): Boolean {
        if (preference.key == "reset_app") {
            AlertDialog.Builder(requireContext())
                .setTitle("Reset App")
                .setMessage("This will delete all routines and reset all settings. Are you sure?")
                .setPositiveButton("Reset") { _, _ ->
                    val dao = RoutinesDatabase.getDatabase(requireContext()).routineDao()
                    runBlocking {
                        val routines = dao.getAllRoutines().first()
                        for (routine in routines) {
                            NotificationScheduler.cancelNotification(requireContext(), routine)
                        }
                        dao.deleteAllRoutines()
                    }

                    PreferenceManager.getDefaultSharedPreferences(requireContext())
                        .edit()
                        .clear()
                        .apply()

                    requireContext()
                        .getSharedPreferences("settings", 0)
                        .edit()
                        .clear()
                        .apply()

                    Toast.makeText(
                        requireContext(),
                        "App reset successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
            return true
        }
        return super.onPreferenceTreeClick(preference)
    }
}