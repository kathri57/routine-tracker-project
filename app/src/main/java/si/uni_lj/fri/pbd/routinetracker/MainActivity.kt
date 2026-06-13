package si.uni_lj.fri.pbd.routinetracker

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import si.uni_lj.fri.pbd.routinetracker.databinding.ActivityMainBinding
import androidx.navigation.ui.navigateUp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import si.uni_lj.fri.pbd.routinetracker.util.RoutineEvaluationWorker

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // inflate layout using view binding
        binding=ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // set the toolbar as the ActionBar
        setSupportActionBar(binding.toolbar)

        // get NavController from the NavHostFragment
        val navHostFragment=supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController=navHostFragment.navController

        // toplevel destinations get hamburger icon, others get back arrow
        appBarConfiguration=AppBarConfiguration(
            setOf(R.id.routineListFragment, R.id.settingsFragment),
            binding.drawerLayout
        )

        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.navView.setupWithNavController(navController)
        // check if app was opened by clicking a notification
        // if so, navigate directly to RoutineDetailsFragment for that routine
        val routineId=intent.getLongExtra(NotificationReceiver.EXTRA_ROUTINE_ID, -1L)
        if (routineId!=-1L) {
            val action=RoutineListFragmentDirections
                .actionRoutineListFragmentToRoutineDetailsFragment(routineId)
            navController.navigate(action)
        }
        requestPermissionsIfNeeded()
        scheduleRoutineEvaluationWorker()
    }

    // request runtime permissions needed for notifications and exact alarms
    private fun requestPermissionsIfNeeded() {
        // POST_NOTIFICATIONS required on Android 13+
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1
                )
            }
        }

        // SCHEDULE_EXACT_ALARM required on Android 12+
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.S) {
            val alarmManager=getSystemService(android.app.AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                // open system settings so user can grant the permissios
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            }
        }
    }
    private fun scheduleRoutineEvaluationWorker() {
        val request = PeriodicWorkRequestBuilder<RoutineEvaluationWorker>(
            1, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "routine_evaluation_work",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
    override fun onResume() {
        super.onResume()
        // store the time when app comes to foreground
        getSharedPreferences("settings", MODE_PRIVATE)
            .edit()
            .putLong("lastForegroundTime", System.currentTimeMillis())
            .apply()
    }

    override fun onPause() {
        super.onPause()
        // store the time when app goes to background
        getSharedPreferences("settings", MODE_PRIVATE)
            .edit()
            .putLong("lastBackgroundTime", System.currentTimeMillis())
            .apply()
    }

    // handle up navigation for fragments that are not top-level destinations
    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment=supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController=navHostFragment.navController
        // appBarConfiguration ensures drawer opens correctly on top-level fragments
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}