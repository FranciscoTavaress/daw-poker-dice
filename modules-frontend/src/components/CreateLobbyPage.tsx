import React, { FormEvent, useReducer } from "react";
import { useNavigate } from "react-router";
import { useAuth } from "../AuthContext";
import { lobbyApi } from "../api/lobbyApi";
import { ApiError } from "../utils/apiErrors";
import "../styles/register.css";
import "../styles/App.css";



type Stage = "editing" | "posting" | "succeed" | "failed";

type State = {
    name: string;
    description: string;
    expectedPlayers: string;
    rounds: string;
    initialBalance: string;
    ante: string;
    error: string | undefined;
    stage: Stage
};

type FieldName = "name" | "description" | "expectedPlayers" | "rounds" | "initialBalance" | "ante";

type Action =
  | { type: "input-change"; field: FieldName; value: string }
  | { type: "post" }
  | { type: "success" }
  | { type: "error"; message: string };


function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };
    case "post":
      return { ...state, stage: "posting", error: undefined };
    case "success":
      return { name: "", description: "", expectedPlayers: "0", rounds: "0", initialBalance: "0", ante: "0", error: undefined, stage: "succeed" };
    case "error":
      return { ...state, stage: "failed", error: action.message };
    default:
      return state;
  }
}


const initialState: State = {
  name: "",
  description: "",
  expectedPlayers: "2",
  rounds: "5",
  initialBalance: "10",
  ante: "2",
  error: undefined,
  stage: "editing",
};


export function CreateLobby() {
    const [state, dispatch] = useReducer(reducer, initialState)
    const navigate = useNavigate()

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()

        dispatch({ type: "post" })

        const expectedPlayers = Number(state.expectedPlayers)
        const rounds = Number(state.rounds)
        const initialBalance = Number(state.initialBalance)
        const ante = Number(state.ante)

        try {
            const lobbyId = await lobbyApi.createLobby({
                name: state.name,
                description: state.description,
                expectedPlayers: expectedPlayers,
                rounds: rounds,
                initialBalance: initialBalance,
                ante: ante,
            });
            dispatch({ type: "success" })
            navigate(`/lobby/${lobbyId}`)
        } catch (err) {
            if (err instanceof ApiError) {
                dispatch({ type: "error", message: err.message })
            } else {
                dispatch({
                type: "error",
                message: "Failed to create lobby",
                });
            }
        }   
    }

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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "name",
                    value: e.target.value,
                  })
                }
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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "description",
                    value: e.target.value,
                  })
                }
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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "expectedPlayers",
                    value: e.target.value,
                  })
                }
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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "rounds",
                    value: e.target.value,
                  })
                }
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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "initialBalance",
                    value: e.target.value,
                  })
                }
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
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "ante",
                    value: e.target.value,
                  })
                }
                required
              />
            </label>
          </div>

          {state.error && (
            <div className="register-error">{state.error}</div>
          )}

          <button
            type="submit"
            className="register-submit-btn"
            disabled={state.stage === "posting"}
          >
            {state.stage === "posting" ? "Creating..." : "Create Lobby"}
          </button>
        </form>
      </div>
    </div>
  );
}

