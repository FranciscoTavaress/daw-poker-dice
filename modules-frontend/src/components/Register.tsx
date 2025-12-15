import React, { useReducer } from "react";
import { useNavigate } from "react-router";
import { userApi } from "../api/userApi";
import { ApiError } from "../utils/apiErrors";
import "../styles/register.css";
import "../styles/App.css";

type Stage = "editing" | "posting" | "succeed" | "failed";

type State = {
  username: string;
  password: string;
  invitationCode: string;
  error: string | undefined;
  stage: Stage;
};

type Action =
  | {
      type: "input-change";
      field: "username" | "password" | "invitationCode";
      value: string;
    }
  | { type: "post" }
  | { type: "success" }
  | { type: "error"; message: string };

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };

    case "post":
      // começar request
      return { ...state, stage: "posting", error: undefined };

    case "success":
      // limpar campos após registo
      return {
        username: "",
        password: "",
        invitationCode: "",
        error: undefined,
        stage: "succeed",
      };

    case "error":
      return { ...state, stage: "failed", error: action.message };

    default:
      return state;
  }
}

const initialState: State = {
  username: "",
  password: "",
  invitationCode: "",
  error: undefined,
  stage: "editing",
};

function validate(username: string, password: string): string | null {
  // mesmas regras e mensagens
  if (username.trim().length <= 3) return "Username must have at least 3 characters.";
  if (password.length < 4) return "Password must have at least 4 characters.";
  return null;
}

export function Register() {
  const [state, dispatch] = useReducer(reducer, initialState);
  const navigate = useNavigate();

  // helper para não repetir dispatch no onChange
  const onChange =
    (field: "username" | "password" | "invitationCode") =>
    (e: React.ChangeEvent<HTMLInputElement>) =>
      dispatch({ type: "input-change", field, value: e.target.value });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // validações antes do request
    const validationError = validate(state.username, state.password);
    if (validationError) {
      dispatch({ type: "error", message: validationError });
      return;
    }

    dispatch({ type: "post" });

    try {
      await userApi.createUser({
        username: state.username,
        password: state.password,
        invitationCode: state.invitationCode,
      });

      dispatch({ type: "success" });
      navigate("/login");
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "error", message: err.message });
      } else {
        dispatch({
          type: "error",
          message: "An error occurred during registration",
        });
      }
    }
  };

  const isPosting = state.stage === "posting";

  return (
    <div className="register-container">
      <div className="register-card screen-fade">
        <h2>Register</h2>

        <form onSubmit={handleSubmit}>
          {/* Username */}
          <div className="register-form-group">
            <label className="register-form-label">
              <span className="register-form-label-text">Username:</span>
              <input
                type="text"
                value={state.username}
                onChange={onChange("username")}
                required
                className="register-form-input"
              />
            </label>
          </div>

          {/* Password */}
          <div className="register-form-group">
            <label className="register-form-label">
              <span className="register-form-label-text">Password:</span>
              <input
                type="password"
                value={state.password}
                onChange={onChange("password")}
                required
                className="register-form-input"
              />
            </label>
          </div>

          {/* Invitation Code */}
          <div className="register-form-group">
            <label className="register-form-label">
              <span className="register-form-label-text">Invitation code:</span>
              <input
                type="text"
                value={state.invitationCode}
                onChange={onChange("invitationCode")}
                required
                className="register-form-input register-form-input-invitation"
              />
            </label>
          </div>

          {/* Error */}
          {state.error && <div className="register-error">{state.error}</div>}

          {/* Submit */}
          <button
            type="submit"
            disabled={isPosting}
            className="register-submit-btn"
          >
            {isPosting ? "Registering..." : "Register"}
          </button>
        </form>
      </div>
    </div>
  );
}
