package org.smartregister;

import android.preference.PreferenceManager;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;
import org.smartregister.p2p.P2PLibrary;
import org.smartregister.p2p.authorizer.P2PAuthorizationService;
import org.smartregister.p2p.model.dao.ReceiverTransferDao;
import org.smartregister.p2p.model.dao.SenderTransferDao;
import org.smartregister.repository.AllSharedPreferences;
import org.smartregister.shadows.ShadowAppDatabase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Created by Ephraim Kigamba - ekigamba@ona.io on 2019-05-31
 */

@Config(shadows = {ShadowAppDatabase.class})
public class CoreLibraryTest extends BaseUnitTest {

    @Mock
    private Context context;

    @Mock
    private P2PAuthorizationService p2PAuthorizationService;

    @Mock
    private ReceiverTransferDao receiverTransferDao;

    @Mock
    private SenderTransferDao senderTransferDao;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Mockito.doReturn(RuntimeEnvironment.application).when(context).applicationContext();
        ReflectionHelpers.setStaticField(P2PLibrary.class, "instance", null);
    }

    @Test
    public void initP2pLibrary() {
        String expectedUsername = "nurse1";
        String expectedTeamIdPassword = "908980dslkjfljsdlf";

        AllSharedPreferences allSharedPreferences
                = new AllSharedPreferences(
                PreferenceManager.getDefaultSharedPreferences(RuntimeEnvironment.application.getApplicationContext())
        );

        allSharedPreferences.updateANMUserName(expectedUsername);
        allSharedPreferences.saveDefaultTeamId(expectedUsername, expectedTeamIdPassword);


        P2PLibrary.Options p2POptions = new P2PLibrary.Options(context.applicationContext(), expectedTeamIdPassword, expectedUsername, p2PAuthorizationService, receiverTransferDao, senderTransferDao);
        P2PLibrary.init(p2POptions);
        P2PLibrary p2PLibrary = P2PLibrary.getInstance();

        assertEquals(expectedUsername, p2PLibrary.getUsername());
    }

    @Test
    public void skipsP2pStartupWithoutATeamAndRetriesWhenLoginProvidesOne() {
        String username = "nurse1";
        AllSharedPreferences preferences = new AllSharedPreferences(
                PreferenceManager.getDefaultSharedPreferences(RuntimeEnvironment.application));
        preferences.updateANMUserName(username);

        CoreLibrary coreLibrary = new CoreLibrary(context, null, new P2POptions(true));
        assertNull(ReflectionHelpers.getStaticField(P2PLibrary.class, "instance"));

        preferences.saveDefaultTeamId(username, " ");
        coreLibrary.initP2pLibrary(username);
        assertNull(ReflectionHelpers.getStaticField(P2PLibrary.class, "instance"));

        preferences.saveDefaultTeamId(username, "team-id");
        coreLibrary.initP2pLibrary(username);
        assertEquals(username, P2PLibrary.getInstance().getUsername());
    }
}
