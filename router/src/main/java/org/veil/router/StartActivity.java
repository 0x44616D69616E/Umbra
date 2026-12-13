package org.veil.router;

import android.content.Intent;
import android.os.Bundle;

public final class StartActivity extends GuardActivity {
    private void dispatch(Intent intent){if("org.veil.router.DISCONNECT_HELP".equals(intent.getAction()))showDisconnectRequired();else startFromBrowser();}
    @Override public void onCreate(Bundle state){super.onCreate(state);if(state==null)dispatch(getIntent());}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);dispatch(intent);}
}
