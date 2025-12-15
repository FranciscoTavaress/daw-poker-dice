import React, { useReducer } from "react";
import { useNavigate } from "react-router";
import { lobbyApi } from "../api/lobbyApi";
import { ApiError } from "../utils/apiErrors";
import { useLobbySubscription } from "../Sse/LobbySubscriptionContext";
import { 
  validateLobbyName, 
  validateLobbyDescription, 
  validateGameRules 
} from "../helpers/validateLobby";

import "../styles/register.css";
import "../styles/App.css";
import { useAuth } from "../AuthContext";

type Stage = "editing" | "posting" | "succeed" | "failed";

type State = {
  name: string;
  description: string;
  expectedPlayers: string;
  rounds: string;
  initialBalance: string;
  ante: string;
  error: string | undefined;
  stage: Stage;
};

type FieldName =
  | "name"
  | "description"
  | "expectedPlayers"
  | "rounds"
  | "initialBalance"
  | "ante";

type Action =
  | { type: "input-change"; field: FieldName; value: string }
  | { type: "post" }
  | { type: "success" }
  | { type: "error"; message: string };

const initialState: State = {
  name: "",
  description: "",
  expectedPlayers: "2",
  rounds: "4",
  initialBalance: "10",
  ante: "2",
  error: undefined,
  stage: "editing",
};

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };

    case "post":
      // começar request
      return { ...state, stage: "posting", error: undefined };

    case "success":
      // reset do form
      return { ...initialState, stage: "succeed" };

    case "error":
      return { ...state, stage: "failed", error: action.message };

    default:
      return state;
  }
}

export function CreateLobby() {
  const [state, dispatch] = useReducer(reducer, initialState);
  const navigate = useNavigate();

  const { watchLobby } = useLobbySubscription();
  const { refreshMe } = useAuth();

  // helper para evitar repetir dispatch no onChange
  const onChange =
    (field: FieldName) =>
    (e: React.ChangeEvent<HTMLInputElement>) =>
      dispatch({ type: "input-change", field, value: e.target.value });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    dispatch({ type: "post" });

    // backend espera números
    const expectedPlayers = Number(state.expectedPlayers);
    const rounds = Number(state.rounds);
    const initialBalance = Number(state.initialBalance);
    const ante = Number(state.ante);

    // Validação do Nome
    const nameError = validateLobbyName(state.name);
    if (nameError) {
      dispatch({ type: "error", message: nameError });
      return;
    }

    // Validação da Descrição
    const descError = validateLobbyDescription(state.description);
    if (descError) {
      dispatch({ type: "error", message: descError });
      return;
    }

    // Validação das Regras de Jogo (Rondas, Players, Dinheiro)
    const rulesError = validateGameRules(
      expectedPlayers,
      rounds,
      initialBalance,
      ante
    );
    if (rulesError) {
      dispatch({ type: "error", message: rulesError });
      return;
    }

    try {
      const lobbyId = await lobbyApi.createLobby({
        name: state.name,
        description: state.description,
        expectedPlayers,
        rounds,
        initialBalance,
        ante,
      });

      // liga SSE do lobby novo + atualiza /me
      watchLobby(lobbyId);
      await refreshMe();

      dispatch({ type: "success" });
      navigate(`/lobby/${lobbyId}`, { replace: true });
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "error", message: err.message });
      } else {
        dispatch({ type: "error", message: "Failed to create lobby" });
      }
    }
  };

  const isPosting = state.stage === "posting";

  return (
    <div className="register-container">
      <div className="register-card screen-fade">
        <h2>Create Lobby</h2>

        <form onSubmit={handleSubmit}>
          {/* Name */}
          <div className="register-form-group">
            <label className="register-form-label">
              Lobby name:
              <input
                className="register-form-input"
                type="text"
                value={state.name}
                onChange={onChange("name")}
                required
              />
            </label>
          </div>

          {/* Description */}
          <div className="register-form-group">
            <label className="register-form-label">
              Description:
              <input
                className="register-form-input"
                type="text"
                value={state.description}
                onChange={onChange("description")}
                required
              />
            </label>
          </div>

          {/* Expected players */}
          <div className="register-form-group">
            <label className="register-form-label">
              Expected players:
              <input
                className="register-form-input"
                type="number"
                min={2}
                value={state.expectedPlayers}
                onChange={onChange("expectedPlayers")}
                required
              />
            </label>
          </div>

          {/* Rounds */}
          <div className="register-form-group">
            <label className="register-form-label">
              Rounds:
              <input
                className="register-form-input"
                type="number"
                min={1}
                value={state.rounds}
                onChange={onChange("rounds")}
                required
              />
            </label>
          </div>

          {/* Initial balance */}
          <div className="register-form-group">
            <label className="register-form-label">
              Initial balance:
              <input
                className="register-form-input"
                type="number"
                min={1}
                value={state.initialBalance}
                onChange={onChange("initialBalance")}
                required
              />
            </label>
          </div>

          {/* Ante */}
          <div className="register-form-group">
            <label className="register-form-label">
              Ante:
              <input
                className="register-form-input"
                type="number"
                min={1}
                value={state.ante}
                onChange={onChange("ante")}
                required
              />
            </label>
          </div>

          {state.error && <div className="register-error">{state.error}</div>}

          <button
            type="submit"
            className="register-submit-btn"
            disabled={isPosting}
          >
            {isPosting ? "Creating..." : "Create Lobby"}
          </button>
        </form>
      </div>
    </div>
  );
}
