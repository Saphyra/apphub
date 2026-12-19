import Endpoint from "common/js/dao/Endpoint";
import RequestMethod from "common/js/dao/RequestMethod";

export const SKYXPLORE_LOBBY_PAGE = "/web/skyxplore/lobby";

export const SKYXPLORE_CREATE_LOBBY = new Endpoint(RequestMethod.PUT, "/api/skyxplore/lobby");
export const SKYXPLORE_LOBBY_IS_IN_LOBBY = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby");
export const SKYXPLORE_LOBBY_VIEW_FOR_PAGE = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/page");
export const SKYXPLORE_LOBBY_GET_ALLIANCES = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/alliances");
export const SKYXPLORE_LOBBY_GET_PLAYERS = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/players");
export const SKYXPLORE_LOBBY_EXIT = new Endpoint(RequestMethod.DELETE, "/api/skyxplore/lobby");
export const SKYXPLORE_LOBBY_CHANGE_ALLIANCE_OF_PLAYER = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/alliance/player/{userId}");
export const SKYXPLORE_LOBBY_CHANGE_ALLIANCE_OF_AI = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/alliance/ai/{userId}");
export const SKYXPLORE_LOBBY_GET_ACTIVE_FRIENDS = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/friends/active");
export const SKYXPLORE_INVITE_TO_LOBBY = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/invite/{friendId}");
export const SKYXPLORE_LOBBY_ACCEPT_INVITATION = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/join/{invitorId}");
export const SKYXPLORE_LOBBY_GET_AIS = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/ai");
export const SKYXPLORE_LOBBY_CREATE_OR_MODIFY_AI = new Endpoint(RequestMethod.PUT, "/api/skyxplore/lobby/ai");
export const SKYXPLORE_LOBBY_REMOVE_AI = new Endpoint(RequestMethod.DELETE, "/api/skyxplore/lobby/ai/{userId}");
export const SKYXPLORE_LOBBY_GET_SETTINGS = new Endpoint(RequestMethod.GET, "/api/skyxplore/lobby/settings");
export const SKYXPLORE_LOBBY_EDIT_SETTINGS = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/settings");
export const SKYXPLORE_LOBBY_START_GAME = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/start");
export const SKYXPLORE_LOBBY_LOAD_GAME = new Endpoint(RequestMethod.POST, "/api/skyxplore/lobby/load-game/{gameId}/{gameSaveId}");
export const SKYXPLORE_DELETE_GAME = new Endpoint(RequestMethod.DELETE, "/api/skyxplore/data/saved-game/{gameId}");
export const SKYXPLORE_DELETE_GAME_SAVE = new Endpoint(RequestMethod.DELETE, "/api/skyxplore/data/saved-game/{gameId}/{gameSaveId}");