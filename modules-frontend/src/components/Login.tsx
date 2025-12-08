import React, { useReducer } from "react";
import { useNavigate } from "react-router";
import { userApi} from "../api/userApi";
import { useAuth } from "../AuthContext";
import { ApiError } from "../utils/apiErrors";
import "../styles/App.css";
import "../styles/login.css";

type Stage = "editing" | "posting" | "succeed" | "failed";

type State = {
  username: string;
  password: string;
  error: string | undefined;
  stage: Stage;
};

// Action types
type Action =
  | { type: "input-change"; field: "username" | "password"; value: string }
  | { type: "post" }
  | { type: "success" }
  | { type: "error"; message: string };

// Reducer
function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };
    case "post":
      return { ...state, stage: "posting", error: undefined };
    case "success":
      return { username: "", password: "", error: undefined, stage: "succeed" };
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
  error: undefined,
  stage: "editing",
};

export function Login() {
  const [state, dispatch] = useReducer(reducer, initialState);
  const { login } = useAuth();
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
      const response = await userApi.createToken({
        username: state.username,
        password: state.password,
      });

      await login(response.token); // colocar o token em localstorage
      dispatch({ type: "success" });
      navigate("/");
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "error", message: err.message });
      } else {
        dispatch({
          type: "error",
          message: "An error occurred during login",
        });
      }
    }
  };

  return (
    <div className="login-container">
      <div className="login-card screen-fade">
        <h2>Login</h2>

        <form onSubmit={handleSubmit}>
          <div className="login-form-group">
            <label className="login-form-label">
              Username:
              <input
                type="text"
                name="username"
                value={state.username}
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "username",
                    value: e.target.value,
                  })
                }
                required
                className="login-form-input"
              />
            </label>
          </div>

          <div className="login-form-group">
            <label className="login-form-label">
              Password:
              <input
                type="password"
                name="password"
                value={state.password}
                onChange={(e) =>
                  dispatch({
                    type: "input-change",
                    field: "password",
                    value: e.target.value,
                  })
                }
                required
                className="login-form-input"
              />
            </label>
          </div>

          {state.error && <div className="login-error">{state.error}</div>}

          <button
            type="submit"
            disabled={state.stage === "posting"}
            className="login-submit-btn"
          >
            {state.stage === "posting" ? "Logging in..." : "Login"}
          </button>
        </form>
      </div>
    </div>
  );
}
