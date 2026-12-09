package io.github.devalisina.wordpixel;
import android.content.*;import android.content.pm.PackageInstaller;import android.widget.Toast;
public final class UpdateReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context context,Intent intent){
  int status=intent.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
  if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){
   Intent confirm=intent.getParcelableExtra(Intent.EXTRA_INTENT);
   if(confirm!=null){confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{context.startActivity(confirm);}catch(RuntimeException e){Toast.makeText(context,"Open WordPixel to retry installation",Toast.LENGTH_LONG).show();}}
  }else if(status!=PackageInstaller.STATUS_SUCCESS){context.getSharedPreferences("wp_update",0).edit().putInt("failed",status).apply();Toast.makeText(context,"Update not installed: "+intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),Toast.LENGTH_LONG).show();}
 }
}
