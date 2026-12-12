package org.meshlink.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import com.google.android.gms.common.*;
import java.util.*;

/** Minimal accessible native UI for the first physical communication milestone. */
public final class MainActivity extends Activity implements SessionController.Observer {
    private SessionController controller;
    private LinearLayout root,content,history;
    private EditText composer;
    private TextView networkStatus;
    private String destination="home", selectedRecipient="";
    private boolean visible,pendingStart;
    private final int navy=Color.rgb(16,36,58), blue=Color.rgb(18,99,206), secondary=Color.rgb(82,97,116);
    @Override protected void attachBaseContext(Context base) {
        String lang=base.getSharedPreferences("local",MODE_PRIVATE).getString("language","en");
        Configuration config=new Configuration(base.getResources().getConfiguration());config.setLocale(Locale.forLanguageTag(lang));super.attachBaseContext(base.createConfigurationContext(config));
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);
        try {controller=new SessionController(getApplicationContext());controller.observer=this;}
        catch(Exception e) {TextView error=new TextView(this);error.setText(R.string.storage_error);setContentView(error);return;}
        if(state!=null) {destination=state.getString("destination","home");selectedRecipient=state.getString("recipient","");}
        draw();
    }
    private int dp(int n){return (int)(getResources().getDisplayMetrics().density*n);}
    private TextView text(String value,int size,int color) {
        TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setPadding(0,dp(8),0,dp(8));v.setTextIsSelectable(true);return v;
    }
    private TextView label(int resource,int size) {return text(getString(resource),size,navy);}
    private Button button(int resource,Runnable action) {
        Button b=new Button(this);b.setText(resource);b.setAllCaps(false);b.setTextSize(16);b.setMinHeight(dp(56));b.setTextColor(blue);b.setOnClickListener(v->action.run());return b;
    }
    private EditText input(int hint) {EditText e=new EditText(this);e.setHint(hint);e.setTextSize(16);e.setMinHeight(dp(56));e.setTextColor(navy);return e;}
    private void note(int resource){new AlertDialog.Builder(this).setMessage(resource).setPositiveButton(android.R.string.ok,null).show();}
    private void draw() {
        composer=null;history=null;
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(Color.rgb(245,247,250));root.setPadding(dp(20),dp(12),dp(20),dp(8));
        root.setOnApplyWindowInsetsListener((view,insets)->{view.setPadding(dp(20),dp(12)+insets.getSystemWindowInsetTop(),dp(20),dp(8)+insets.getSystemWindowInsetBottom());return insets;});
        TextView title=label(R.string.app_name,28);title.setTypeface(null,Typeface.BOLD);root.addView(title);
        TextView warning=text(getString(R.string.experimental),12,Color.rgb(130,60,0));root.addView(warning);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);scroll.addView(content);
        if(controller.profile().isEmpty()) profile(); else {
            switch(destination) {case "nearby":nearby();break;case "chats":chats();break;case "map":content.addView(label(R.string.map_unavailable,16));break;case "more":more();break;default:home();}
            HorizontalScrollView navScroll=new HorizontalScrollView(this);LinearLayout nav=new LinearLayout(this);navScroll.addView(nav);root.addView(navScroll);
            int[] labels={R.string.home,R.string.chats,R.string.nearby,R.string.map,R.string.more};String[] routes={"home","chats","nearby","map","more"};
            for(int i=0;i<labels.length;i++){final String route=routes[i];Button b=button(labels[i],()->navigate(route));b.setSelected(destination.equals(route));nav.addView(b);}
        }
        setContentView(root);root.requestApplyInsets();
    }
    private void profile() {
        content.addView(label(R.string.welcome,26));content.addView(label(R.string.profile_note,16));
        EditText name=input(R.string.name);content.addView(name);
        content.addView(button(R.string.create,()->{if(controller.saveProfile(name.getText().toString().trim()))draw();else name.setError(getString(R.string.invalid_name));}));
        language();content.addView(label(R.string.limitations,14));
    }
    private void home() {
        content.addView(label(R.string.welcome,26));content.addView(text(getString(R.string.saved_profile,controller.profile()),16,secondary));
        networkStatus=label(controller.status,16);content.addView(networkStatus);
        content.addView(button(R.string.nearby,()->navigate("nearby")));content.addView(button(R.string.chats,()->navigate("chats")));
        content.addView(button(R.string.safe,()->note(R.string.future)));content.addView(button(R.string.assistance,()->note(R.string.future)));
        content.addView(label(R.string.limitations,14));
    }
    private void nearby() {
        networkStatus=label(controller.status,20);networkStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);content.addView(networkStatus);
        content.addView(label(R.string.permission_note,14));content.addView(button(controller.running||controller.starting?R.string.stop:R.string.start,()->{if(controller.running||controller.starting){controller.stop();draw();}else explainPermissions();}));
        content.addView(text(getString(R.string.connected_count,controller.sessions.size()),16,secondary));content.addView(label(R.string.devices,20));
        if(controller.discovered.isEmpty())content.addView(label(R.string.no_devices,16));
        for(Map.Entry<String,String> peer:new LinkedHashMap<>(controller.discovered).entrySet()) {
            content.addView(text(peer.getValue(),17,navy));
            if(!controller.sessions.containsKey(peer.getKey()))content.addView(button(R.string.connect,()->controller.request(peer.getKey())));
        }
    }
    private void chats() {
        content.addView(label(R.string.compose,20));Map<String,String> contacts=controller.contacts();
        if(contacts.isEmpty())content.addView(label(R.string.no_contacts,16));
        else {
            ArrayList<String> ids=new ArrayList<>(contacts.keySet());ArrayList<String> names=new ArrayList<>();
            for(String id:ids)names.add(contacts.get(id)+" · "+id.substring(0,8));
            Spinner recipients=new Spinner(this);recipients.setMinimumHeight(dp(48));recipients.setContentDescription(getString(R.string.recipient));
            recipients.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
            int chosen=ids.indexOf(selectedRecipient);recipients.setSelection(Math.max(0,chosen));selectedRecipient=ids.get(Math.max(0,chosen));
            recipients.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int position,long id){selectedRecipient=ids.get(position);}public void onNothingSelected(AdapterView<?> p){}});content.addView(recipients);
            composer=input(R.string.message_hint);composer.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);composer.setText(controller.draft());
            composer.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){controller.draft(s.toString());}public void afterTextChanged(Editable e){}});content.addView(composer);
            content.addView(button(R.string.send,()->{controller.queue(selectedRecipient,composer.getText().toString());}));
        }
        content.addView(label(R.string.history,20));history=new LinearLayout(this);history.setOrientation(LinearLayout.VERTICAL);content.addView(history);renderHistory();
    }
    private void renderHistory() {
        if(history==null)return;history.removeAllViews();if(controller.messages.isEmpty())history.addView(label(R.string.no_messages,16));
        for(Store.Message message:controller.messages) {
            LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(16),dp(8),dp(16),dp(8));
            GradientDrawable bg=new GradientDrawable();bg.setColor(message.incoming?Color.WHITE:Color.rgb(225,237,252));bg.setCornerRadius(dp(16));card.setBackground(bg);
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.bottomMargin=dp(12);history.addView(card,params);
            card.addView(text(message.body,16,navy));int state=R.string.queued;
            if(message.incoming)state=R.string.incoming;else switch(message.state){case "TRANSFERRING":state=R.string.transferring;break;case "DESTINATION_DELIVERED":state=R.string.delivered;break;case "EXPIRED":state=R.string.expired;break;case "RETRY_SCHEDULED":state=R.string.retry;break;case "CANCELLED":state=R.string.cancelled;break;}
            card.addView(text(getString(state),14,secondary));card.addView(text(android.text.format.DateFormat.getDateFormat(this).format(new Date(message.created))+" "+android.text.format.DateFormat.getTimeFormat(this).format(new Date(message.created)),12,secondary));
        }
    }
    private void more(){content.addView(label(R.string.settings_note,16));language();content.addView(label(R.string.language_review,14));content.addView(label(R.string.limitations,16));}
    private void language(){content.addView(button(R.string.language,()->{String current=getSharedPreferences("local",MODE_PRIVATE).getString("language","en");getSharedPreferences("local",MODE_PRIVATE).edit().putString("language",current.equals("en")?"ne":"en").commit();recreate();}));}
    private void navigate(String route){destination=route;draw();}
    private String[] permissions(){ArrayList<String> values=new ArrayList<>();if(Build.VERSION.SDK_INT<=32){values.add(Manifest.permission.ACCESS_COARSE_LOCATION);values.add(Manifest.permission.ACCESS_FINE_LOCATION);}if(Build.VERSION.SDK_INT>=31){values.add(Manifest.permission.BLUETOOTH_SCAN);values.add(Manifest.permission.BLUETOOTH_CONNECT);values.add(Manifest.permission.BLUETOOTH_ADVERTISE);}if(Build.VERSION.SDK_INT>=33)values.add(Manifest.permission.NEARBY_WIFI_DEVICES);return values.toArray(new String[0]);}
    private void explainPermissions(){new AlertDialog.Builder(this).setTitle(R.string.permissions).setMessage(R.string.permission_note).setNegativeButton(R.string.cancel,null).setPositiveButton(R.string.continue_action,(d,w)->{ArrayList<String> missing=new ArrayList<>();for(String permission:permissions())if(checkSelfPermission(permission)!=PackageManager.PERMISSION_GRANTED)missing.add(permission);if(missing.isEmpty())startSession();else requestPermissions(missing.toArray(new String[0]),10);}).show();}
    private void startSession(){if(GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(this)!=ConnectionResult.SUCCESS){note(R.string.play_error);return;}controller.start();draw();}
    @Override public void onRequestPermissionsResult(int request,String[] perms,int[] results){super.onRequestPermissionsResult(request,perms,results);if(request==10){for(String permission:permissions())if(checkSelfPermission(permission)!=PackageManager.PERMISSION_GRANTED){note(R.string.denied);return;}if(visible)startSession();else pendingStart=true;}}
    @Override public void changed(){if(controller==null || !visible)return;if(destination.equals("nearby"))draw();else if(destination.equals("home")&&networkStatus!=null)networkStatus.setText(controller.status);else if(destination.equals("chats")){renderHistory();}}
    @Override public void approval(String endpoint,String alias,String code){if(!visible){controller.approve(endpoint,false);return;}new AlertDialog.Builder(this).setTitle(R.string.compare).setMessage(getString(R.string.compare_note,alias,code)).setCancelable(false).setPositiveButton(R.string.approve,(d,w)->controller.approve(endpoint,true)).setNegativeButton(R.string.reject,(d,w)->controller.approve(endpoint,false)).show();}
    @Override public void queued(String body){if(controller.draft().equals(body)){controller.draft("");if(composer!=null && composer.getText().toString().equals(body))composer.setText("");}}
    @Override protected void onResume(){super.onResume();visible=true;if(pendingStart){pendingStart=false;startSession();}else if(controller!=null)changed();}
    @Override protected void onPause(){visible=false;if(controller!=null)controller.stop();super.onPause();}
    @Override protected void onSaveInstanceState(Bundle state){state.putString("destination",destination);state.putString("recipient",selectedRecipient);super.onSaveInstanceState(state);}
    @Override public void onBackPressed(){if(!destination.equals("home")){navigate("home");}else super.onBackPressed();}
    @Override protected void onDestroy(){if(controller!=null)controller.close();super.onDestroy();}
}
