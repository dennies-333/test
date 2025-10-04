package com.example.kiosk

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.UserManager

class DeviceAdminReceiver : DeviceAdminReceiver() {
    
    companion object {
        fun getComponentName(context: Context): ComponentName {
            return ComponentName(context.applicationContext, DeviceAdminReceiver::class.java)
        }
        
        fun isDeviceOwner(context: Context): Boolean {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            return dpm.isDeviceOwnerApp(context.packageName)
        }
        
        fun setupKioskMode(context: Context) {
            if (!isDeviceOwner(context)) return
            
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val adminComponent = getComponentName(context)
            
            try {
                // Lock task mode (kiosk mode)
                dpm.setLockTaskPackages(adminComponent, arrayOf(context.packageName))
                
                // Disable keyguard (lock screen)
                dpm.setKeyguardDisabled(adminComponent, true)
                
                // Disable status bar
                dpm.setStatusBarDisabled(adminComponent, true)
                
                // Set user restrictions
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_SAFE_BOOT)
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_FACTORY_RESET)
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_ADD_USER)
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_INSTALL_UNKNOWN_SOURCES)
                dpm.addUserRestriction(adminComponent, UserManager.DISALLOW_CONFIG_WIFI)
                
                // Keep screen on
                dpm.setGlobalSetting(adminComponent, "stay_on_while_plugged_in", "7")
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        setupKioskMode(context)
    }
    
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        super.onProfileProvisioningComplete(context, intent)
        setupKioskMode(context)
        
        // Launch the app
        val launchIntent = Intent(context, MainActivity::class.java)
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    }
}