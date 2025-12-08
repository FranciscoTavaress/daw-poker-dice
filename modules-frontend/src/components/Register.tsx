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

// Action types
type Action =
  | { type: "input-change", field: "username" | "password" | "invitationCode" , value: string }
  | { type: "post" }
  | { type: "success" }
  | { type: "error", message: string }


// Reducer function
function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };
    case "post":
      return { ...state, stage: "posting", error: undefined };
    case "success":
      return { username: "", password: "", invitationCode: "", error: undefined, stage: "succeed" };
    case "error":
      return { ...state, stage: "failed", error: action.message };
    default:
      return state;
  }
}


// Initial state
const initialState: State = {
  username: "",
  password: "",
  invitationCode: "",
  error: undefined,
  stage: "editing",
};


export function Register() {
  const [state, dispatch] = useReducer(reducer, initialState);
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    if (state.username.trim().length <= 3) {
      dispatch({
        type: "error",
        message: "Username must have at least 3 characters.",
      });
      return;
    }

    if (state.password.length < 4) {
      dispatch({
        type: "error",
        message: "Password must have at least 4 characters.",
      });
      return;
    }

    dispatch({ type: "post" });


    try {
      await userApi.createUser({
        username: state.username,
        password: state.password,
        invitationCode: state.invitationCode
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
                  onChange={(e) =>
                    dispatch({
                      type: "input-change",
                      field: "username",
                      value: e.target.value,
                    })
                  }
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
                  onChange={(e) =>
                    dispatch({
                      type: "input-change",
                      field: "password",
                      value: e.target.value,
                    })
                  }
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
                  onChange={(e) =>
                    dispatch({
                      type: "input-change",
                      field: "invitationCode",
                      value: e.target.value,
                    })
                  }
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
              disabled={state.stage === "posting"}
              className="register-submit-btn"
            >
              {state.stage === "posting" ? "Registering..." : "Register"}
            </button>
          </form>
        </div>
      </div>
  )
}
