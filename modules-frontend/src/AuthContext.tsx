import React, {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
} from "react";
import { User } from "./types";
import { userApi, getAuthHeaders } from "./api/userApi";
import { useFetch } from "./hooks/useFetch";

interface AuthContextType {
  user: User | null;
  token: string | null;

  login: (token: string) => Promise<void>;
  logout: () => Promise<void>;

  isLoading: boolean;
  refreshMe: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  // token persistido no localStorage
  const [token, setToken] = useState<string | null>(() =>
    localStorage.getItem("token")
  );

  // usado para forçar refetch do /me
  const [meVersion, setMeVersion] = useState(0);

  // headers dependem do token
  const authHeaders = useMemo(() => getAuthHeaders(), [token]);

  // só faz fetch do /me se houver token
  const meUrl = token ? `/users/me?v=${meVersion}` : undefined;

  const userState = useFetch<User>(meUrl, {
    headers: authHeaders,
  });

  useEffect(() => {
    // se /me falhar com token → sessão inválida
    if (userState.type === "error" && token) {
      localStorage.removeItem("token");
      setToken(null);
    }
  }, [userState.type, token]);

  const refreshMe = async () => {
    // força refetch do /me
    setMeVersion((v) => v + 1);
  };

  const login = async (newToken: string) => {
    // guardar token e refazer /me
    localStorage.setItem("token", newToken);
    setToken(newToken);
    setMeVersion((v) => v + 1);
  };

  const logout = async () => {
    try {
      // tenta logout no backend
      await userApi.logout();
    } finally {
      // limpar sempre token local
      localStorage.removeItem("token");
      setToken(null);
      setMeVersion((v) => v + 1);
    }
  };

  // user só existe quando o /me já carregou
  const user = token && userState.type === "loaded" ? userState.payload : null;

  // loading apenas enquanto há token e fetch ativo
  const isLoading =
    token !== null &&
    (userState.type === "begin" || userState.type === "loading");

  return (
    <AuthContext.Provider
      value={{ user, token, login, logout, isLoading, refreshMe }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}
