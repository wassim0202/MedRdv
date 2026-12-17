package com.medirvd;
import android.app.*;
import android.content.*;
import android.database.sqlite.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.view.inspector.WindowInspector;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.*;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.util.*;

public class ParcoursTest {
    final Instrumentation inst=InstrumentationRegistry.getInstrumentation();
    final Context ctx=inst.getTargetContext();
    Activity screen(Class<?> type) throws Exception {
        Activity[] current={null};
        for(int i=0;i<100;i++){
            Thread.sleep(200);
            inst.runOnMainSync(()->{
                for(Activity a:ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED))
                    if(type.isInstance(a)) current[0]=a;
            });
            if(current[0]!=null){inst.waitForIdleSync();Thread.sleep(400);return current[0];}
        }
        throw new AssertionError(type.getName());
    }
    void click(Activity a,int id){
        inst.runOnMainSync(()->{View v=a.findViewById(id);assertNotNull(v);assertTrue(v.isEnabled());v.performClick();});
    }
    void shot(Activity a,String name){
        inst.runOnMainSync(()->{
            View v=a.getWindow().getDecorView();
            Bitmap b=Bitmap.createBitmap(432,432*v.getHeight()/v.getWidth(),Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(b);
            canvas.scale(432f/v.getWidth(),432f/v.getWidth());
            v.draw(canvas);
            try(FileOutputStream f=ctx.openFileOutput(name+".png",Context.MODE_PRIVATE)){
                b.compress(Bitmap.CompressFormat.PNG,100,f);
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
    DatePicker find(View v){
        if(v instanceof DatePicker)return (DatePicker)v;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++){DatePicker p=find(g.getChildAt(i));if(p!=null)return p;}
        }
        return null;
    }
    void pick(Activity form,Calendar c) throws Exception {
        click(form,R.id.bookingDate);
        inst.waitForIdleSync();
        Thread.sleep(500);
        inst.runOnMainSync(()->{
            for(View root:WindowInspector.getGlobalWindowViews()){
                DatePicker picker=find(root);
                if(picker!=null){
                    picker.updateDate(c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));
                    root.findViewById(android.R.id.button1).performClick();
                    return;
                }
            }
            fail("Calendrier");
        });
        inst.waitForIdleSync();
    }

    void fill(Activity a,int id,String text){
        inst.runOnMainSync(()->((EditText)a.findViewById(id)).setText(text));
    }

    View byText(View v,String label){
        if(v instanceof TextView && label.contentEquals(((TextView)v).getText())) return v;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++){
                View found=byText(g.getChildAt(i),label);
                if(found!=null)return found;
            }
        }
        return null;
    }

    void choose(String text) throws Exception {
        inst.waitForIdleSync();
        Thread.sleep(350);
        inst.runOnMainSync(()->{
            for(View root:WindowInspector.getGlobalWindowViews()){
                View v=byText(root,text);
                if(v==null || !v.isShown()) continue;
                while(v.getParent() instanceof View && !(v.getParent() instanceof ListView) && !v.isClickable())
                    v=(View)v.getParent();
                if(v.getParent() instanceof ListView){
                    ListView list=(ListView)v.getParent();
                    int pos=list.getPositionForView(v);
                    list.performItemClick(v,pos,list.getItemIdAtPosition(pos));
                    return;
                }
                if(v.performClick())return;
            }
            fail("Action absente : "+text);
        });
        inst.waitForIdleSync();
    }

    void positive() throws Exception {
        inst.waitForIdleSync();
        Thread.sleep(350);
        inst.runOnMainSync(()->{
            for(View root:WindowInspector.getGlobalWindowViews()){
                View button=root.findViewById(android.R.id.button1);
                if(button!=null && button.isShown()){button.performClick();return;}
            }
            fail("Dialogue absent");
        });
        inst.waitForIdleSync();
    }

    void phone(String value){
        inst.runOnMainSync(()->{
            for(View root:WindowInspector.getGlobalWindowViews()){
                EditText tel=root.findViewById(R.id.etEditTel);
                if(tel!=null){tel.setText(value);return;}
            }
            fail("Champ téléphone absent");
        });
    }

    @Test public void parcoursPatient() throws Exception {
        // L'installation principale ne doit jamais recevoir les inscriptions de ce test.
        org.junit.Assume.assumeTrue(ctx.getPackageName().equals("com.medirvd.validation"));
        org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT>=29);
        SessionManager session=new SessionManager(ctx);
        session.logout();
        inst.startActivitySync(new Intent(ctx,SplashActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
        Activity login=screen(LoginActivity.class);
        shot(login,"01-connexion");
        click(login,R.id.tvAllerInscription);
        Activity register=screen(RegisterActivity.class);
        String email="test"+System.currentTimeMillis()+"@example.com";
        fill(register,R.id.etRegisterNom,"Test");
        fill(register,R.id.etRegisterPrenom,"Lina");
        fill(register,R.id.etRegisterEmail,email);
        fill(register,R.id.etRegisterPassword,"TestRdv123");
        fill(register,R.id.etRegisterConfirmPassword,"TestRdv123");
        fill(register,R.id.etRegisterTelephone,"123");
        click(register,R.id.btnSinscrire);
        assertFalse(session.isLoggedIn());
        fill(register,R.id.etRegisterTelephone,"0612345678");
        click(register,R.id.btnSinscrire);
        Activity home=screen(AccueilActivity.class);
        int patient=session.getPatientId();
        assertTrue(patient>1);
        click(home,R.id.btnMenuQuick);
        choose("À propos");
        positive();
        click(home,R.id.btnMenuQuick);
        choose("Déconnexion");
        positive();
        login=screen(LoginActivity.class);
        fill(login,R.id.etLoginEmail,email);
        fill(login,R.id.etLoginPassword,"TestRdv123");
        click(login,R.id.btnSeConnecter);
        home=screen(AccueilActivity.class);
        assertEquals(patient,session.getPatientId());
        shot(home,"02-accueil");
        click(home,R.id.btnCardTrouverMedecin);
        Activity list=screen(ListeMedecinsActivity.class);
        fill(list,R.id.etSearchNom,"Inexistant");
        assertEquals(View.VISIBLE,list.findViewById(R.id.layoutEmptyState).getVisibility());
        click(list,R.id.btnClearFilters);
        fill(list,R.id.etSearchNom,"Benali");
        inst.runOnMainSync(()->((Spinner)list.findViewById(R.id.spinnerSpecialite)).setSelection(1));
        inst.waitForIdleSync();
        Thread.sleep(600);
        assertEquals("1 médecin",((TextView)list.findViewById(R.id.tvCountMedecins)).getText().toString());
        shot(list,"03-recherche");
        click(list,R.id.btnVoirMedecin);
        Activity detail=screen(DetailMedecinActivity.class);
        shot(detail,"04-medecin");
        click(detail,R.id.btnPrendreRdv);
        Activity form=screen(PrendreRdvActivity.class);
        assertEquals("create",form.getIntent().getStringExtra("mode"));
        Calendar date=Calendar.getInstance();
        date.add(Calendar.DATE,1);
        while(date.get(Calendar.DAY_OF_WEEK)!=Calendar.SUNDAY)date.add(Calendar.DATE,1);
        pick(form,date);
        assertFalse(form.findViewById(R.id.bookingConfirm).isEnabled());
        date.add(Calendar.DATE,1);
        pick(form,date);
        Spinner slot=form.findViewById(R.id.bookingSlot);
        assertTrue(slot.getCount()>3);
        inst.runOnMainSync(()->slot.setSelection(2));
        fill(form,R.id.bookingReason,"Consultation de suivi");
        inst.waitForIdleSync();
        shot(form,"05-reservation");
        click(form,R.id.bookingConfirm);
        Activity confirm=screen(ConfirmationRdvActivity.class);
        shot(confirm,"06-confirmation");
        int id=confirm.getIntent().getIntExtra("rendezVousId",0);
        RendezVousRepository repo=new RendezVousRepository(ctx);
        RendezVous b=repo.getById(id);
        assertTrue(b.getCreatedAt()>0);
        assertEquals("Consultation de suivi",b.getMotif());
        assertEquals("10:00",b.getHeure());
        assertEquals(-1,repo.insertRendezVous(patient,1,b.getDebut(),""));
        assertEquals(-1,repo.insertRendezVous(patient,2,b.getDebut(),""));
        assertEquals(-1,repo.insertRendezVous(patient,1,1000,""));
        assertEquals(-1,repo.insertRendezVous(patient,1,b.getDebut()+60000,""));
        click(confirm,R.id.bookingConfirm);
        Activity rdvs=screen(MesRdvActivity.class);
        click(rdvs,R.id.btnMenuRdv);
        choose("Modifier");
        Activity edit=screen(PrendreRdvActivity.class);
        assertEquals("edit",edit.getIntent().getStringExtra("mode"));
        Spinner choices=edit.findViewById(R.id.bookingSlot);
        assertEquals(2,choices.getSelectedItemPosition());
        assertEquals(b.getMotif(),((EditText)edit.findViewById(R.id.bookingReason)).getText().toString());
        date.add(Calendar.DATE,1);
        pick(edit,date);
        inst.runOnMainSync(()->choices.setSelection(3));
        fill(edit,R.id.bookingReason,"Contrôle annuel");
        inst.waitForIdleSync();
        shot(edit,"07-modification");
        click(edit,R.id.bookingConfirm);
        rdvs=screen(MesRdvActivity.class);
        RendezVous updated=repo.getById(id);
        assertEquals(b.getCreatedAt(),updated.getCreatedAt());
        assertEquals("Contrôle annuel",updated.getMotif());
        assertEquals("10:30",updated.getHeure());
        assertEquals(1,repo.getByPatientId(patient).size());
        assertEquals("10:30",((TextView)rdvs.findViewById(R.id.tvRdvHeureItem)).getText().toString());
        shot(rdvs,"08-mes-rdv");
        click(rdvs,R.id.btnMenuRdv);
        choose("Voir");
        Activity details=screen(ConfirmationRdvActivity.class);
        assertEquals(id,details.getIntent().getIntExtra("rendezVousId",0));
        click(details,R.id.bookingConfirm);
        rdvs=screen(MesRdvActivity.class);
        click(rdvs,R.id.btnMenuRdv);
        choose("Annuler");
        positive();
        assertEquals("ANNULE",repo.getById(id).getStatut());
        assertNull(repo.getNextForPatient(patient));
        assertEquals(-1,repo.updateRendezVous(id,patient,1,b.getDebut(),""));
        click(rdvs,R.id.btnMenuRdv);
        inst.waitForIdleSync();
        inst.runOnMainSync(()->{
            for(View root:WindowInspector.getGlobalWindowViews()){
                assertNull(byText(root,"Modifier"));
                assertNull(byText(root,"Annuler"));
            }
        });
        choose("Voir");
        click(screen(ConfirmationRdvActivity.class),R.id.bookingBack);
        home=screen(AccueilActivity.class);
        click(home,R.id.btnMenuQuick);
        choose("Mon profil");
        Activity profile=screen(ProfilActivity.class);
        click(profile,R.id.btnModifierProfil);
        inst.waitForIdleSync();
        phone("");
        positive();
        assertEquals("0612345678",session.getTelephone());
        phone("+212712345678");
        positive();
        assertEquals("+212712345678",PatientRepository.getInstance(ctx).getById(patient).getTelephone());
        Thread.sleep(500);
        shot(profile,"09-profil");
        click(profile,R.id.btnRetourProfil);
        click(screen(AccueilActivity.class),R.id.btnDeconnexion);
        positive();
        screen(LoginActivity.class);
        assertFalse(session.isLoggedIn());
        Accounts accounts=new Accounts(ctx);
        accounts.authenticate("karim.tazi@email.com","password123").run();
        assertNull(repo.getById(id));
        assertTrue(repo.getByPatientId(patient).isEmpty());
        assertFalse(repo.cancelRendezVous(id,patient));
        session.logout();
    }
}
