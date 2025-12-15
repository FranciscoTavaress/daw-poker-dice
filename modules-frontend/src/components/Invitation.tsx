import React, { useReducer } from "react";
import { userApi } from "../api/userApi";
import { ApiError } from "../utils/apiErrors";
import { useAuth } from "../AuthContext";
import "../styles/invitation.css";
import "../styles/App.css";
import { delay } from "../helpers/delay";

type Stage = "idle" | "posting" | "success" | "failed";

type State = {
  invitationCode: string;
  error?: string;
  stage: Stage;
};

type Action =
  | { type: "post" }
  | { type: "success"; code: string }
  | { type: "error"; message: string }
  | { type: "reset" };

const initialState: State = {
  invitationCode: "",
  error: undefined,
  stage: "idle",
};

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "post":
      return { ...state, stage: "posting", error: undefined };

    case "success":
      return { invitationCode: action.code, error: undefined, stage: "success" };

    case "error":
      return { ...state, stage: "failed", error: action.message };

    case "reset":
      return initialState;

    default:
      return state;
  }
}

export function Invitation() {
  const { token } = useAuth();
  const [state, dispatch] = useReducer(reducer, initialState);

  // só users autenticados podem gerar
  if (!token) return null;

  const isPosting = state.stage === "posting";
  const hasCode = !!state.invitationCode;

  const handleGenerate = async () => {
    dispatch({ type: "post" });

    try {
      const code = await userApi.createInvitation(token);

      // delay só para dar "efeito" visual
      await delay(1.5);

      dispatch({ type: "success", code });
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "error", message: err.message });
      } else {
        dispatch({
          type: "error",
          message: "Something went wrong while generating your invitation.",
        });
      }
    }
  };

  return (
    <div className="invitation-container">
      <div className="invitation-card screen-fade">
        <h2 className="invitation-title">Invitation</h2>
        <p className="invitation-subtitle">Invite your friends over!</p>

        <div className="invitation-result">
          {hasCode ? (
            <>
              <p className="invitation-result-text">
                Now share this code carefully with your friend:
              </p>
              <div
                key={state.invitationCode}
                className="invitation-code-box invitation-code-box-pop"
              >
                {state.invitationCode}
              </div>
            </>
          ) : (
            <p className="invitation-helper">
              Generate a one-time invitation code and send it to a friend so
              they can join Chelas Poker Dice.
            </p>
          )}

          {isPosting && (
            <div className="invitation-loading-bar">
              <div className="invitation-loading-bar-inner" />
            </div>
          )}
        </div>

        {state.error && <div className="invitation-error">{state.error}</div>}

        <button
          type="button"
          onClick={handleGenerate}
          disabled={isPosting}
          className={
            "invitation-generate-btn" +
            (isPosting ? " invitation-generate-btn-loading" : "")
          }
        >
          {isPosting
            ? "Generating..."
            : hasCode
            ? "Generate another"
            : "Generate new invitation"}
        </button>
      </div>
    </div>
  );
}
