import Button from "common/component/input/Button";
import "./saved_game.css";
import { SKYXPLORE_DELETE_GAME_SAVE, SKYXPLORE_LOBBY_LOAD_GAME, SKYXPLORE_LOBBY_PAGE } from "modules/feature/skyxplore/lobby/SkyXploreLobbyEndpoints";
import { useState } from "react";
import useLoader from "common/hook/Loader";
import useRefresh from "common/hook/Refresh";
import { SKYXPLORE_GET_GAME_SAVED } from "../../SkyXploreMainMenuEndpoints";
import Stream from "common/js/collection/Stream";
import LocalDateTime from "common/js/date/LocalDateTime";

const SavedGame = ({ localizationHandler, savedGame, deleteGameCallback, setDisplaySpinner }) => {
    const [loadGameSaves, setLoadGameSaves] = useState(false);

    const deleteGame = (e) => {
        e.stopPropagation();
        deleteGameCallback(savedGame);
    }

    return (
        <div
            className={"skyxplore-saved-game button" + (loadGameSaves ? " expanded" : "")}
            onClick={() => setLoadGameSaves(!loadGameSaves)}
        >
            {savedGame.gameName}

            <Button
                className="skyxplore-delete-game-button"
                label={localizationHandler.get("delete")}
                onclick={deleteGame}
            />

            {loadGameSaves &&
                <GameSaves
                    gameId={savedGame.gameId}
                    localizationHandler={localizationHandler}
                    setDisplaySpinner={setDisplaySpinner}
                />
            }
        </div>
    );
}

const GameSaves = ({ localizationHandler, gameId, setDisplaySpinner }) => {
    const [gameSaves, setGameSaves] = useState([]);
    const [refreshCounter, refresh] = useRefresh();

    useLoader({
        request: SKYXPLORE_GET_GAME_SAVED.createRequest(null, { gameId: gameId }),
        setDisplaySpinner,
        mapper: setGameSaves,
        listener: [refreshCounter]
    });

    return new Stream(gameSaves)
        .sorted((a, b) => b.savedAt.localeCompare(a.savedAt))
        .map(gameSave => <GameSave
            key={gameSave.gameSaveId}
            localizationHandler={localizationHandler}
            gameSave={gameSave}
            setDisplaySpinner={setDisplaySpinner}
            reloadSaves={refresh}
        />
        )
        .toList();
}

const GameSave = ({ localizationHandler, gameSave, setDisplaySpinner, reloadSaves }) => {
    return (
        <div
            className="button skyxplore-game-save"
            onClick={loadGameSave}
        >
            {LocalDateTime.fromLocalDateTime(gameSave.savedAt).format()}

            <Button
                className="skyxplore-delete-game-save-button"
                label={localizationHandler.get("delete")}
                onclick={deleteGameSave}
            />
        </div>
    );

    async function deleteGameSave() {
        await SKYXPLORE_DELETE_GAME_SAVE.createRequest(null, { gameId: gameSave.gameId, gameSaveId: gameSave.gameSaveId })
            .send(setDisplaySpinner);

        reloadSaves();
    }

    async function loadGameSave(e) {
        e.stopPropagation();

        await SKYXPLORE_LOBBY_LOAD_GAME.createRequest(null, { gameId: gameSave.gameId, gameSaveId: gameSave.gameSaveId })
            .send(setDisplaySpinner);

        window.location.href = SKYXPLORE_LOBBY_PAGE;
    }
}

export default SavedGame;