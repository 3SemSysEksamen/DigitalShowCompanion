import {useState} from "react"

export default function Profile({title, children}){

    return (
        <article className="profile">
            <h3>{title}</h3>
            {children}
            </article>
    )
}