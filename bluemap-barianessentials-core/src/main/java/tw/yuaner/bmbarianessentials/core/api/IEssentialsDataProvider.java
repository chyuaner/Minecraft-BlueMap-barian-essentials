package tw.yuaner.bmbarianessentials.core.api;

import tw.yuaner.bmbarianessentials.core.model.HomeEntry;
import tw.yuaner.bmbarianessentials.core.model.WarpEntry;

import java.util.Collection;

/**
 * Interface to fetch warp, dimension warp, and home destinations from Essentials.
 */
public interface IEssentialsDataProvider {
    /**
     * Retrieves all public warps.
     *
     * @return Collection of warp entries
     */
    Collection<WarpEntry> getWarps();

    /**
     * Retrieves all dimension warps (dimension spawns).
     *
     * @return Collection of dimension warp entries
     */
    Collection<WarpEntry> getDimWarps();

    /**
     * Retrieves player homes.
     *
     * @param onlinePlayersOnly whether to restrict to currently online players
     * @return Collection of home entries
     */
    Collection<HomeEntry> getHomes(boolean onlinePlayersOnly);
}
