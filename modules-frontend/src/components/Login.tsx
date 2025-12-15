import React, { useReducer } from "react";
import { useNavigate } from "react-router";
import { userApi } from "../api/userApi";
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

type Action =
  | { type: "input-change"; field: "username" | "password"; value: string }
  | { type: "post" }
  | { type: "success" }
  | { type: "error"; message: string };

function reducer(state: State, action: Action): State {
  switch (action.type) {
    case "input-change":
      return { ...state, [action.field]: action.value };
    case "post":
      // começa request
      return { ...state, stage: "posting", error: undefined };
    case "success":
      // limpa campos
      return { username: "", password: "", error: undefined, stage: "succeed" };
    case "error":
      return { ...state, stage: "failed", error: action.message };
    default:
      return state;
  }
}

const initialState: State = {
  username: "",
  password: "",
  error: undefined,
  stage: "editing",
};

function validate(username: string, password: string): string | null {
  // mesmos checks/mensagens
  if (username.trim().length <= 3) return "Username must have at least 3 characters.";
  if (password.length < 4) return "Password must have at least 4 characters.";
  return null;
}

export function Login() {
  const [state, dispatch] = useReducer(reducer, initialState);
  const { login } = useAuth();
  const navigate = useNavigate();

  // evita repetir dispatch em cada input
  const onChange =
    (field: "username" | "password") =>
    (e: React.ChangeEvent<HTMLInputElement>) =>
      dispatch({ type: "input-change", field, value: e.target.value });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    // validações rápidas antes do request
    const validationError = validate(state.username, state.password);
    if (validationError) {
      dispatch({ type: "error", message: validationError });
      return;
    }

    dispatch({ type: "post" });

    try {
      const response = await userApi.createToken({
        username: state.username,
        password: state.password,
      });

      // guarda token e carrega /me
      await login(response.token);

      dispatch({ type: "success" });
      navigate("/");
    } catch (err) {
      if (err instanceof ApiError) {
        dispatch({ type: "error", message: err.message });
      } else {
        dispatch({ type: "error", message: "An error occurred during login" });
      }
    }
  };

  const isPosting = state.stage === "posting";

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
                onChange={onChange("username")}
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
                onChange={onChange("password")}
                required
                className="login-form-input"
              />
            </label>
          </div>

          {state.error && <div className="login-error">{state.error}</div>}

          <button type="submit" disabled={isPosting} className="login-submit-btn">
            {isPosting ? "Logging in..." : "Login"}
          </button>
        </form>
      </div>
    </div>
  );
}
