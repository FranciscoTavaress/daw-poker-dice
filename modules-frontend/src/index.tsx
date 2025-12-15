import React from "react";
import { createRoot } from "react-dom/client";
import { createBrowserRouter, RouterProvider } from "react-router";

import { AuthProvider } from "./AuthContext";
import { LobbySubscriptionProvider } from "./Sse/LobbySubscriptionContext";

import { Layout } from "./components/DefaultLayout";
import { ProtectedRoute } from "./components/ProtectedRoute";

import { HomePage } from "./components/HomePage";
import { Login } from "./components/Login";
import { Register } from "./components/Register";
import { About } from "./components/About";
import { Invitation } from "./components/Invitation";
import { UserProfile } from "./components/UserProfile";
import { CreateLobby } from "./components/CreateLobbyPage";
import { Lobbies } from "./components/Lobbies";
import { LobbyView } from "./components/LobbyView";
import { LobbyRoom } from "./components/LobbyRoom";

import { MatchSubscriptionProvider } from "./Sse/MatchSubscriptionContext";
import { MatchLayout } from "./components/MatchLayout";
import { BeginRoundPage } from "./components/BeginRoundPage";
import { RoundPage } from "./components/RoundPage";


const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: "login", element: <Login /> },
      { path: "register", element: <Register /> },
      { path: "about", element: <About /> },
      {
        path: "invitation",
        element: (
          <ProtectedRoute>
            <Invitation />
          </ProtectedRoute>
        ),
      },
      {
        path: "me",
        element: (
          <ProtectedRoute>
            <UserProfile />
          </ProtectedRoute>
        ),
      },
      {
        path: "create-lobby",
        element: (
          <ProtectedRoute>
            <CreateLobby />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobbies",
        element: (
          <ProtectedRoute>
            <Lobbies />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobbies/:id/view",
        element: (
          <ProtectedRoute>
            <LobbyView />
          </ProtectedRoute>
        ),
      },
      {
        path: "lobby/:id",
        element: (
          <ProtectedRoute>
            <LobbyRoom />
          </ProtectedRoute>
        ),
      },
    ],
  },
  {
    path: "/match/:matchId",
    element: (
      <ProtectedRoute>
        <MatchSubscriptionProvider>
          <MatchLayout />
        </MatchSubscriptionProvider>
      </ProtectedRoute>
    ),
    children: [
      { path: "begin", element: <BeginRoundPage /> },
      { path: "round", element: <RoundPage /> },
    ]
  }
]);

createRoot(document.getElementById("container")!).render(
  <AuthProvider>
    <LobbySubscriptionProvider>
      <RouterProvider router={router} />
    </LobbySubscriptionProvider>
  </AuthProvider>
);
