package com.collins.myfinalproject.data.remote

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

val supabase = createSupabaseClient(
    supabaseUrl = "https://lfidwdzmjwnruwbtvryl.supabase.co",
    supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImxmaWR3ZHptanducnV3YnR2cnlsIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgxNTA0NTgsImV4cCI6MjA5MzcyNjQ1OH0.TAuN9DAB1MP3q1-Cmw3jrAvTkKjPYxgo4UhocJYhgAk"
) {
    install(Auth)
    install(Postgrest)
    install(Storage)
}
