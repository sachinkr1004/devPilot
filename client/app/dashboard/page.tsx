// "use client"

// import { useCurrentUser } from '@/hooks/use-auth'
// import React from 'react'

// const DashboardPage = () => {
//   const {data:user, isLoading} = useCurrentUser();

//   console.log(user, isLoading)
  
//   return (
//     <>
//       <div>ComponentName</div>
//       <img src="https://images.pexels.com/photos/33116177/pexels-photo-33116177.jpeg" alt="Girl in a jacket" width="500vw" height="500vh"/>
//     </>
//   )
// }

// export default DashboardPage





"use client";

import { RequireAuth } from "@/components/providers/require-auth";
import { AppShell } from "@/components/layout/app-shell";
import { RepoDashboard } from "@/components/dashboard/repo-dashboard";

export default function DashboardPage() {
  return (
    <RequireAuth>
      <AppShell hideHeader>
        <RepoDashboard/>
      </AppShell>
    </RequireAuth>
  );
}