package org.example.gc03.Client.ClientModelHelpers;

import javafx.beans.value.ObservableValueBase;

/**
 * An observable wrapper for {@link ClientTile} that extends JavaFX's ObservableValueBase.
 * This class allows ClientTile objects to be observed for changes, making them suitable
 * for use in JavaFX data binding scenarios.
 *
 * <p>When the wrapped ClientTile is updated,
 * all registered listeners will be notified of the change through the JavaFX
 * observable value mechanism.</p>
 */

public class ObservableClientTile extends ObservableValueBase<ClientTile> {
    /** ClientTile associated*/
    private ClientTile clientTile;

    /**
     * Constructs a new ObservableClientTile with the specified initial ClientTile.
     *
     * @param clientTile the initial ClientTile to wrap; may be null
     */
    public ObservableClientTile(ClientTile clientTile) {
        this.clientTile = clientTile;
    }

    /**
     * Returns the current ClientTile value.
     *
     * @return the current ClientTile, or null if none has been set
     */
    @Override
    public ClientTile getValue() {
        return clientTile;
    }

    /**
     * Sets a new ClientTile value and notifies all registered listeners of the change.
     * This method triggers the observable value change event, causing any bound
     * properties or registered listeners to be updated.
     *
     * @param clientTile the new ClientTile to set; may be null
     */
    public void setClientTile(ClientTile clientTile) {
        this.clientTile = clientTile;
        fireValueChangedEvent();
    }
}
